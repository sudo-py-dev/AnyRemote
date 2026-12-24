package com.anyremote.remote.service

import android.content.Context
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.RemoteProfile
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IRTransmitter
import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.ir.IrResult
import com.anyremote.remote.ir.RemoteKey

/** Turns a key of one remote into its signal. The app and the widget both send with this. */
class RemoteSignals(private val context: Context, val remote: CatalogRemote) {
    suspend fun send(key: RemoteKey, codeset: Int = SavedRemotes.codeset(context, remote.id)): IrResult =
        IRTransmitter.send(
            context,
            remote.commands?.pulses(key) ?: IrCodebook.pulses(remote.device.id, codeset, key)
        )

    /** Saves the state only after it was sent, so the app shows what the air conditioner knows. */
    suspend fun send(state: AcState): IrResult {
        val result = IRTransmitter.send(context, state.toPulses(remote.acProtocol))
        if (result == IrResult.SENT) SavedRemotes.setAcState(context, remote.id, state)
        return result
    }

    companion object {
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
