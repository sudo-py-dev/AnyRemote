package com.anyremote.remote.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IrResult
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.service.AppLocale
import com.anyremote.remote.service.RemoteSignals
import com.anyremote.remote.service.SavedRemotes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Handles the presses on the widget. Not exported, so only this app's own widget can reach it, and
 * no other app can make the phone send signals.
 */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key =
            when (intent.action) {
                ACTION_POWER -> RemoteKey.POWER
                ACTION_UP -> RemoteKey.VOLUME_UP
                else -> return
            }
        val app = context.applicationContext
        val pending = goAsync()
        scope.launch {
            try {
                // One at a time, so two quick presses on Power turn it on and then off.
                val message = presses.withLock { send(app, key) }.message ?: return@launch
                withContext(Dispatchers.Main) {
                    // why a toast: a widget has no screen for a snackbar
                    Toast.makeText(app, AppLocale.wrap(app).getText(message), Toast.LENGTH_SHORT).show()
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun send(context: Context, key: RemoteKey): IrResult {
        val id = SavedRemotes.lastUsed(context)?.id ?: return IrResult.FAILED
        val remote = RemoteDatabase.load(context)?.find(id) ?: return IrResult.FAILED
        val signals = RemoteSignals(context, remote)
        if (!remote.sendsAcState) return signals.send(key)
        val last = SavedRemotes.acState(context, id)
        return signals.send(last?.copy(power = !last.power) ?: AcState())
    }

    companion object {
        const val ACTION_POWER = "com.anyremote.remote.widget.ACTION_WIDGET_POWER"
        const val ACTION_UP = "com.anyremote.remote.widget.ACTION_WIDGET_UP"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val presses = Mutex()
    }
}
