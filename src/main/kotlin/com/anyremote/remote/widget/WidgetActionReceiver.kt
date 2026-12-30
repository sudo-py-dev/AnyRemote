package com.anyremote.remote.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.data.RemoteId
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

/** One press on the widget: the remote it was drawn for, and the key that was pressed. */
internal data class WidgetPress(val id: RemoteId, val key: RemoteKey)

/**
 * The press an intent carries, or null when it does not carry one whole. The remote and the key
 * travel with the press, so a widget that still shows the previous remote can never send to the
 * remote that replaced it. The action and the key must agree.
 */
internal fun widgetPress(intent: Intent): WidgetPress? {
    val key = intent.getStringExtra(WidgetActionReceiver.EXTRA_KEY)
        ?.let { name -> RemoteKey.entries.firstOrNull { it.name == name } }
        ?: return null
    val action = when (key) {
        RemoteKey.POWER -> WidgetActionReceiver.ACTION_POWER
        RemoteKey.VOLUME_UP -> WidgetActionReceiver.ACTION_UP
        else -> return null
    }
    if (intent.action != action) return null
    if (!intent.hasExtra(WidgetActionReceiver.EXTRA_DEVICE)) return null
    if (!intent.hasExtra(WidgetActionReceiver.EXTRA_BRAND)) return null
    val id = RemoteId(
        intent.getIntExtra(WidgetActionReceiver.EXTRA_DEVICE, -1),
        intent.getIntExtra(WidgetActionReceiver.EXTRA_BRAND, -1)
    )
    return WidgetPress(id, key)
}

/**
 * Whether this press may still send. The remote must still be saved, and the key must be one it
 * really has. Volume up on an air conditioner is never a power toggle in disguise.
 */
internal fun widgetPressAllowed(remote: CatalogRemote, key: RemoteKey, saved: Boolean): Boolean {
    if (!saved) return false
    return when (key) {
        RemoteKey.POWER -> RemoteSignals.hasPower(remote)
        RemoteKey.VOLUME_UP -> !remote.sendsAcState && RemoteSignals.hasVolume(remote)
        else -> false
    }
}

/**
 * Handles the presses on the widget. Not exported, so only this app's own widget can reach it, and
 * no other app can make the phone send signals.
 */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val press = widgetPress(intent) ?: return
        val app = context.applicationContext
        val pending = goAsync()
        scope.launch {
            try {
                // One at a time, so two quick presses on Power turn it on and then off.
                val message = presses.withLock { send(app, press) }.message ?: return@launch
                withContext(Dispatchers.Main) {
                    // why a toast: a widget has no screen for a snackbar
                    Toast.makeText(app, AppLocale.wrap(app).getText(message), Toast.LENGTH_SHORT).show()
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun send(context: Context, press: WidgetPress): IrResult {
        // Checked again here, not only when the widget was drawn: the remote may be gone by now,
        // and the press must go to the remote on the widget, never to the one used last.
        val remote = RemoteDatabase.load(context)?.find(press.id) ?: return IrResult.FAILED
        if (!widgetPressAllowed(remote, press.key, SavedRemotes.isSaved(context, press.id))) {
            return IrResult.FAILED
        }
        val signals = RemoteSignals(context, remote)
        return if (remote.sendsAcState) signals.toggleAc() else signals.send(press.key)
    }

    companion object {
        const val ACTION_POWER = "com.anyremote.remote.widget.ACTION_WIDGET_POWER"
        const val ACTION_UP = "com.anyremote.remote.widget.ACTION_WIDGET_UP"
        const val EXTRA_DEVICE = "widgetDevice"
        const val EXTRA_BRAND = "widgetBrand"
        const val EXTRA_KEY = "widgetKey"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val presses = Mutex()
    }
}
