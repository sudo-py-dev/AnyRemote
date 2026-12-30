package com.anyremote.remote.service

import com.anyremote.remote.ir.IrResult
import java.util.Collections
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AcMailboxTest {
    /** A first send that stays on the air until the test lets it finish. */
    private class Gate {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val sent: MutableList<Int> = Collections.synchronizedList(mutableListOf())

        suspend fun send(temp: Int): IrResult {
            sent += temp
            if (temp == FIRST) {
                started.complete(Unit)
                release.await()
            }
            return IrResult.SENT
        }

        companion object {
            const val FIRST = 24
        }
    }

    @Test fun `holding temp up sends only the newest waiting state`() = runBlocking {
        val mailbox = AcMailbox()
        val gate = Gate()
        val first = async(Dispatchers.Default) { mailbox.latest { gate.send(24) } }
        gate.started.await()
        // One thread for the presses, so they arrive in the order the finger made them.
        val presses = Dispatchers.Default.limitedParallelism(1)
        val waiting = listOf(25, 26, 27).map { temp ->
            async(presses) { mailbox.latest { gate.send(temp) } }
        }
        delay(SETTLE_MS)
        gate.release.complete(Unit)
        assertEquals(IrResult.SENT, first.await())
        assertEquals(
            listOf(IrResult.SUPERSEDED, IrResult.SUPERSEDED, IrResult.SENT),
            waiting.map { it.await() }
        )
        assertEquals(listOf(24, 27), gate.sent.toList())
    }

    @Test fun `two power toggles in turn are never merged into one`() = runBlocking {
        val mailbox = AcMailbox()
        val gate = Gate()
        val first = async(Dispatchers.Default) { mailbox.latest { gate.send(24) } }
        gate.started.await()
        val presses = Dispatchers.Default.limitedParallelism(1)
        val toggles = listOf(1, 2).map { turn ->
            async(presses) { mailbox.inTurn { gate.send(turn) } }
        }
        delay(SETTLE_MS)
        gate.release.complete(Unit)
        first.await()
        assertEquals(listOf(IrResult.SENT, IrResult.SENT), toggles.map { it.await() })
        assertEquals(listOf(24, 1, 2), gate.sent.toList())
    }

    @Test fun `a newer state replaces a waiting toggle, a later toggle still runs after it`() = runBlocking {
        val mailbox = AcMailbox()
        val gate = Gate()
        val first = async(Dispatchers.Default) { mailbox.latest { gate.send(24) } }
        gate.started.await()
        val staleToggle = async(Dispatchers.Default) { mailbox.inTurn { gate.send(1) } }
        delay(SETTLE_MS)
        val newest = async(Dispatchers.Default) { mailbox.latest { gate.send(27) } }
        delay(SETTLE_MS)
        val laterToggle = async(Dispatchers.Default) { mailbox.inTurn { gate.send(2) } }
        delay(SETTLE_MS)
        gate.release.complete(Unit)
        first.await()
        assertEquals(IrResult.SUPERSEDED, staleToggle.await())
        assertEquals(IrResult.SENT, newest.await())
        assertEquals(IrResult.SENT, laterToggle.await())
        assertEquals(listOf(24, 27, 2), gate.sent.toList())
    }

    @Test fun `leaving the screen does not stop a send that already started`() = runBlocking {
        val mailbox = AcMailbox()
        val gate = Gate()
        val caller = launch(Dispatchers.Default) { mailbox.latest { gate.send(24) } }
        gate.started.await()
        caller.cancel()
        gate.release.complete(Unit)
        withTimeout(TIMEOUT_MS) { caller.join() }
        assertTrue(caller.isCancelled)
        assertEquals(listOf(24), gate.sent.toList())
    }

    @Test fun `a send that throws fails alone and the next one still goes`() = runBlocking {
        val mailbox = AcMailbox()
        val broken = mailbox.latest { throw IllegalStateException("broken") }
        val next = mailbox.latest { IrResult.SENT }
        assertEquals(IrResult.FAILED, broken)
        assertEquals(IrResult.SENT, next)
    }

    private companion object {
        const val SETTLE_MS = 100L
        const val TIMEOUT_MS = 5_000L
    }
}
