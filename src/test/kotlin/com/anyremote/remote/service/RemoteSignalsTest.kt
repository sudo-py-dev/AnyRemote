package com.anyremote.remote.service

import com.anyremote.remote.data.Brand
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.DeviceType
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.ir.AcState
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RemoteSignalsTest {
    private val context = RuntimeEnvironment.getApplication()

    /** A transmitter that holds the first signal on the air until the test lets it finish. */
    private class Air {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val frames: MutableList<Int> = Collections.synchronizedList(mutableListOf())

        suspend fun transmit(pulses: IntArray): IrResult {
            frames += pulses.size
            if (frames.size == 1) {
                started.complete(Unit)
                release.await()
            }
            return IrResult.SENT
        }
    }

    private fun ac(brand: Int): CatalogRemote {
        val maker = Brand(brand, "Maker$brand", "popular")
        return CatalogRemote(
            RemoteId(DeviceIds.AC, brand),
            DeviceType(DeviceIds.AC, "AC", listOf(maker)),
            maker
        )
    }

    @Test fun `widget and app toggles take turns, so two toggles end where they started`() = runBlocking {
        val remote = ac(9101)
        SavedRemotes.setAcState(context, remote.id, AcState(power = true, temp = 22))
        val air = Air()
        val widget = RemoteSignals(context, remote, air::transmit)
        val app = RemoteSignals(context, remote, air::transmit)
        val first = async(Dispatchers.Default) { widget.toggleAc() }
        air.started.await()
        val second = async(Dispatchers.Default) { app.toggleAc() }
        delay(SETTLE_MS)
        air.release.complete(Unit)
        assertEquals(IrResult.SENT, first.await())
        assertEquals(IrResult.SENT, second.await())
        assertEquals(2, air.frames.size)
        assertEquals(AcState(power = true, temp = 22), SavedRemotes.acState(context, remote.id))
    }

    @Test fun `holding temp up across screens still sends only the newest state`() = runBlocking {
        val remote = ac(9102)
        val air = Air()
        val app = RemoteSignals(context, remote, air::transmit)
        val first = async(Dispatchers.Default) { app.send(AcState(temp = 24)) }
        air.started.await()
        val presses = Dispatchers.Default.limitedParallelism(1)
        val waiting = listOf(25, 26).map { temp ->
            async(presses) { app.send(AcState(temp = temp)) }
        }
        delay(SETTLE_MS)
        air.release.complete(Unit)
        assertEquals(IrResult.SENT, first.await())
        assertEquals(listOf(IrResult.SUPERSEDED, IrResult.SENT), waiting.map { it.await() })
        assertEquals(2, air.frames.size)
        assertEquals(26, SavedRemotes.acState(context, remote.id)?.temp)
    }

    @Test fun `a cancelled caller still leaves the sent state saved`() = runBlocking {
        val remote = ac(9103)
        val air = Air()
        val app = RemoteSignals(context, remote, air::transmit)
        val caller = launch(Dispatchers.Default) { app.send(AcState(power = false, temp = 19)) }
        air.started.await()
        caller.cancel()
        air.release.complete(Unit)
        withTimeout(TIMEOUT_MS) { caller.join() }
        assertTrue(caller.isCancelled)
        assertEquals(AcState(power = false, temp = 19), SavedRemotes.acState(context, remote.id))
    }

    private companion object {
        const val SETTLE_MS = 100L
        const val TIMEOUT_MS = 5_000L
    }
}
