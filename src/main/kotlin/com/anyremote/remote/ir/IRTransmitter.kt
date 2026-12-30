package com.anyremote.remote.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import androidx.annotation.StringRes
import com.anyremote.remote.R
import com.anyremote.remote.crash.guard
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/** What happened to a signal. [message] tells the person, and is null when all is well. */
enum class IrResult(@StringRes val message: Int?) {
    SENT(null),

    /** A newer state replaced this one before it was sent, so nothing went out for it. */
    SUPERSEDED(null),
    NO_EMITTER(R.string.ir_no_emitter),
    DENIED(R.string.ir_permission_denied),
    FAILED(R.string.ir_error)
}

object IRTransmitter {
    /** One lane, so signals leave in the order the person pressed the keys. */
    private val lane = Dispatchers.IO.limitedParallelism(1)

    fun hasEmitter(context: Context): Boolean =
        runCatching { manager(context)?.hasIrEmitter() == true }.getOrDefault(false)

    /** Sends off the main thread, because Android waits until the whole signal is out. */
    suspend fun send(context: Context, pulses: IntArray, dispatcher: CoroutineDispatcher = lane): IrResult =
        withContext(dispatcher) {
            if (pulses.isEmpty()) return@withContext IrResult.FAILED
            // Once this signal has its turn it goes out whole, even if the person leaves the
            // screen meanwhile. A signal still waiting for its turn can still be dropped.
            withContext(NonCancellable) {
                guard("send signal", onError = {}) {
                    val manager = manager(context)
                    when {
                        manager?.hasIrEmitter() != true -> IrResult.NO_EMITTER
                        else -> transmit(manager, pulses)
                    }
                } ?: IrResult.FAILED
            }
        }

    private fun transmit(manager: ConsumerIrManager, pulses: IntArray) = try {
        manager.transmit(IrCodebook.CARRIER_HZ, pulses)
        IrResult.SENT
    } catch (_: SecurityException) {
        IrResult.DENIED
    }

    private fun manager(context: Context) = context.getSystemService(ConsumerIrManager::class.java)
}
