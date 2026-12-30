package com.anyremote.remote.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.core.net.toUri
import com.anyremote.remote.MainActivity
import com.anyremote.remote.R
import com.anyremote.remote.crash.guard
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.service.AppLocale
import com.anyremote.remote.service.RemoteSignals
import com.anyremote.remote.service.SavedRemotes
import com.anyremote.remote.service.ShortcutHelper
import com.anyremote.remote.ui.helpers.defaultName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The remote that was used last, on the home screen. It only draws. A press on a button goes to
 * [WidgetActionReceiver], which no other app can reach.
 */
class RemoteWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        scope.launch {
            try {
                draw(context)
            } finally {
                pending?.finish()
            }
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        /** After every change in the app, so the widget is always true. */
        fun refresh(context: Context) {
            scope.launch { draw(context) }
        }

        private suspend fun draw(context: Context) {
            guard("draw widget", onError = {}) {
                val manager = AppWidgetManager.getInstance(context) ?: return
                val name = ComponentName(context, RemoteWidgetProvider::class.java)
                if (manager.getAppWidgetIds(name).isEmpty()) return
                val saved = SavedRemotes.lastUsed(context)
                val remote = saved?.let { RemoteDatabase.load(context)?.find(it.id) }
                manager.updateAppWidget(name, views(AppLocale.wrap(context), remote, saved?.name))
            }
        }

        internal fun views(context: Context, remote: CatalogRemote?, name: String?): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.remote_widget)
            val title = name ?: remote?.defaultName(context) ?: context.getString(R.string.main_page_empty)
            views.setTextViewText(R.id.widget_name, title)
            val open = context.getString(if (remote == null) R.string.add_remote else R.string.widget_open)
            views.setTextViewText(R.id.btn_widget_open, open)
            show(views, R.id.btn_widget_power, remote != null && RemoteSignals.hasPower(remote))
            show(views, R.id.btn_widget_up, remote != null && RemoteSignals.hasVolume(remote))
            if (remote != null) {
                views.setOnClickPendingIntent(R.id.btn_widget_power, press(context, remote, RemoteKey.POWER))
                views.setOnClickPendingIntent(R.id.btn_widget_up, press(context, remote, RemoteKey.VOLUME_UP))
            }
            val app =
                if (remote != null) {
                    ShortcutHelper.openIntent(context, remote.id)
                        .setData("anyremote://widget/open/${remote.id}".toUri())
                } else {
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            views.setOnClickPendingIntent(
                R.id.btn_widget_open,
                PendingIntent.getActivity(context, 0, app, FLAGS)
            )
            return views
        }

        private fun show(views: RemoteViews, id: Int, visible: Boolean) =
            views.setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)

        /**
         * The press for one button, carrying its remote and key. The data names both, so each
         * remote and key is its own PendingIntent: redrawing the widget for another remote can
         * never rewrite the target of a press on the widget still showing the old one.
         */
        internal fun pressIntent(context: Context, remote: CatalogRemote, key: RemoteKey): Intent {
            val action = when (key) {
                RemoteKey.POWER -> WidgetActionReceiver.ACTION_POWER
                else -> WidgetActionReceiver.ACTION_UP
            }
            return Intent(context, WidgetActionReceiver::class.java)
                .setAction(action)
                .setData("anyremote://widget/press/${remote.id}/${key.name}".toUri())
                .putExtra(WidgetActionReceiver.EXTRA_DEVICE, remote.id.device)
                .putExtra(WidgetActionReceiver.EXTRA_BRAND, remote.id.brand)
                .putExtra(WidgetActionReceiver.EXTRA_KEY, key.name)
        }

        private fun press(context: Context, remote: CatalogRemote, key: RemoteKey) =
            PendingIntent.getBroadcast(context, key.ordinal, pressIntent(context, remote, key), FLAGS)
    }
}
