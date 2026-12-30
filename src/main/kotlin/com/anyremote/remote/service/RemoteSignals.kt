package com.anyremote.remote.service

import android.content.Context
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.RemoteProfile
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IRTransmitter
import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.ir.IrResult
import com.anyremote.remote.ir.RemoteKey
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Turns a key of one remote into its signal. The app and the widget both send with this. */
class RemoteSignals(
    context: Context,
    val remote: CatalogRemote,
    private val transmit: suspend (IntArray) -> IrResult =
        { pulses -> IRTransmitter.send(context.applicationContext, pulses) }
) {
    // The app context, so a waiting signal never keeps a screen alive.
    private val app = context.applicationContext

    suspend fun send(key: RemoteKey, codeset: Int = SavedRemotes.codeset(app, remote.id)): IrResult =
        transmit(remote.commands?.pulses(key) ?: IrCodebook.pulses(remote.device.id, codeset, key))

    /**
     * Sends the whole state. Only the newest waiting state goes out, so holding Temp + does not
     * queue stale temperatures behind the signal on the air. Saves the state only after it was
     * sent, so the app shows what the air conditioner knows.
     */
    suspend fun send(state: AcState): IrResult = mailbox().latest { acLock().withLock { sendNow(state) } }

    /**
     * Turns the power over, from the last state that was really sent. The read, the send and the
     * save are one turn under the same lock the app uses, so a widget press and an app press can
     * never both toggle from the same stale state.
     */
    suspend fun toggleAc(): IrResult = mailbox().inTurn {
        acLock().withLock {
            val last = SavedRemotes.acState(app, remote.id)
            sendNow(last?.copy(power = !last.power) ?: AcState())
        }
    }

    private suspend fun sendNow(state: AcState): IrResult = withContext(NonCancellable) {
        // The signal and its save finish together, even if the caller goes away meanwhile.
        // Otherwise the air conditioner would know a state the app never saved.
        val result = transmit(state.toPulses(remote.acProtocol))
        if (result == IrResult.SENT) SavedRemotes.setAcState(app, remote.id, state)
        result
    }

    private fun mailbox(): AcMailbox = mailboxes.getOrPut(remote.id) { AcMailbox() }

    private fun acLock(): Mutex = acLocks.getOrPut(remote.id) { Mutex() }

    companion object {
        // One mailbox and one lock per air conditioner, shared by the app and the widget,
        // because each of them makes its own RemoteSignals for the same remote.
        private val mailboxes = ConcurrentHashMap<RemoteId, AcMailbox>()
        private val acLocks = ConcurrentHashMap<RemoteId, Mutex>()

        /** The key that shows best if a device answers. */
        fun testKey(remote: CatalogRemote): RemoteKey = (remote.brand.profile as? RemoteProfile.Buttons)?.testKey
            ?: when (remote.device.id) {
                DeviceIds.FAN -> RemoteKey.SPEED_UP
                DeviceIds.AUDIO -> RemoteKey.MUTE
                else -> RemoteKey.POWER
            }

        fun hasVolume(remote: CatalogRemote): Boolean = remote.commands?.keys?.containsKey(RemoteKey.VOLUME_UP)
            ?: (
                remote.device.id !in
                    listOf(DeviceIds.AC, DeviceIds.FAN, DeviceIds.PROJECTOR, DeviceIds.CAMERA)
                )

        fun hasPower(remote: CatalogRemote): Boolean =
            remote.commands?.keys?.containsKey(RemoteKey.POWER) ?: (remote.device.id != DeviceIds.CAMERA)
    }
}
