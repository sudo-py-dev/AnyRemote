package com.anyremote.remote.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IRTransmitter
import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.service.FavoriteManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Handles the widget's button taps. Declared android:exported="false", so only this app's own
 * PendingIntents can reach it; other apps can't make the phone fire IR codes.
 */
class WidgetActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_POWER = "com.anyremote.remote.widget.ACTION_WIDGET_POWER"
        const val ACTION_UP = "com.anyremote.remote.widget.ACTION_WIDGET_UP"
        private const val TV_DEVICE_ID = 1

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        // Taps are handled one at a time, so two quick Power taps read and save the AC state in
        // order instead of both sending the same frame.
        private val taps = Mutex()
    }

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val action = intent.action
        if (action != ACTION_POWER && action != ACTION_UP) return
        val app = context.applicationContext
        // Sending blocks for the whole frame, so it goes through IRTransmitter's background
        // lane (in key-press order with the app's own keys) instead of the main thread.
        val pending = goAsync()
        scope.launch {
            try {
                taps.withLock {
                    when (action) {
                        ACTION_POWER -> {
                            val on = !FavoriteManager.getWidgetAcPower(app)
                            if (IRTransmitter.send(app, AcState(power = on).toPulses())) {
                                FavoriteManager.setWidgetAcPower(app, on)
                            }
                        }
                        ACTION_UP ->
                            IRTransmitter.send(
                                app,
                                IrCodebook.pulses(TV_DEVICE_ID, codeset = 1, RemoteKey.VOLUME_UP),
                            )
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
