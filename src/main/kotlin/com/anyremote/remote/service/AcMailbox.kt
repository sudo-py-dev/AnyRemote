package com.anyremote.remote.service

import com.anyremote.remote.ir.IrResult
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The waiting signals of one air conditioner. Holding Temp + repeats faster than a whole state
 * can go out, so a waiting state is worthless once a newer one exists: [latest] replaces every
 * waiting signal instead of queueing behind it. A power toggle is not a state, it is a turn:
 * [inTurn] signals wait in line and are never merged, because two toggles must end where they
 * started. A newer state still replaces a waiting toggle, since the state already says whether
 * the power is on.
 *
 * The mailbox sends on its own scope, so leaving the screen never stops a signal that was
 * already asked for, and never leaves the saved state behind the air conditioner.
 */
internal class AcMailbox(private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)) {
    private class Waiting(val send: suspend () -> IrResult) {
        val result = CompletableDeferred<IrResult>()
    }

    private val lock = Any()
    private val waiting = ArrayDeque<Waiting>()
    private val sending = AtomicBoolean(false)

    /** Sends [send] after the signal on the air, dropping every signal still waiting. */
    suspend fun latest(send: suspend () -> IrResult): IrResult = submit(Waiting(send), replaceWaiting = true)

    /** Sends [send] after everything already waiting. Only a newer state can replace it. */
    suspend fun inTurn(send: suspend () -> IrResult): IrResult = submit(Waiting(send), replaceWaiting = false)

    private suspend fun submit(next: Waiting, replaceWaiting: Boolean): IrResult {
        val start = synchronized(lock) {
            if (replaceWaiting) {
                waiting.forEach { it.result.complete(IrResult.SUPERSEDED) }
                waiting.clear()
            }
            waiting.addLast(next)
            sending.compareAndSet(false, true)
        }
        if (start) scope.launch { drain() }
        return next.result.await()
    }

    private suspend fun drain() {
        while (true) {
            val next = synchronized(lock) {
                waiting.pollFirst() ?: run {
                    sending.set(false)
                    null
                }
            } ?: return
            next.result.complete(
                try {
                    next.send()
                } catch (_: Throwable) { // Throwable, so a broken send never wedges the mailbox
                    IrResult.FAILED
                }
            )
        }
    }
}
