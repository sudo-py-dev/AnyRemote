package com.anyremote.remote.service

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.IconCompat
import com.anyremote.remote.MainActivity
import com.anyremote.remote.R
import com.anyremote.remote.crash.guard
import com.anyremote.remote.data.RemoteId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Remotes on the home screen and in the long-press menu of the app's icon. */
object ShortcutHelper {
    private const val ICON_PX = 432
    private const val EXTRA_DEVICE = "deviceId"
    private const val EXTRA_BRAND = "brandId"

    /** One lane, so two quick changes to the same shortcut arrive in order. */
    private val lane = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + lane)

    /** Opens the app on one remote. Named after its exact target, so no other app can take it. */
    fun openIntent(context: Context, id: RemoteId): Intent = Intent(context, MainActivity::class.java)
        .setAction(Intent.ACTION_VIEW)
        .putExtra(EXTRA_DEVICE, id.device)
        .putExtra(EXTRA_BRAND, id.brand)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    /** Another app can send any numbers, so the caller still checks that this remote is saved. */
    fun readIntent(intent: Intent?): RemoteId? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        return RemoteId(intent.getIntExtra(EXTRA_DEVICE, -1), intent.getIntExtra(EXTRA_BRAND, -1))
    }

    /** A shortcut to a removed remote says so, and works again after Undo. */
    fun syncSavedShortcut(context: Context, id: RemoteId) = inBackground("sync shortcut") { syncNow(context, id) }

    internal fun syncNow(context: Context, id: RemoteId) {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return
        val ids = listOf(shortcutId(id))
        if (SavedRemotes.isSaved(context, id)) {
            // A pinned shortcut works again after Undo. The icon menu gets the remote back
            // the next time it is opened, through addToIconMenu.
            manager.enableShortcuts(ids)
        } else {
            // Out of the icon menu at once, and a pinned one stays only to say it was removed.
            manager.removeDynamicShortcuts(ids)
            manager.disableShortcuts(ids, AppLocale.wrap(context).getText(R.string.remote_removed))
        }
    }

    fun renameShortcut(context: Context, id: RemoteId, name: String) =
        inBackground("rename shortcut") { renameNow(context, id, name) }

    internal fun renameNow(context: Context, id: RemoteId, name: String) {
        // Both places a shortcut can live: pinned on the home screen and in the icon menu.
        // Updating only the pinned one left the old name in the menu.
        val known = ShortcutManagerCompat.getShortcuts(
            context,
            ShortcutManagerCompat.FLAG_MATCH_PINNED or ShortcutManagerCompat.FLAG_MATCH_DYNAMIC
        )
        if (known.any { it.id == shortcutId(id) }) {
            ShortcutManagerCompat.updateShortcuts(context, listOf(build(context, id, name)))
        }
    }

    /** Puts this remote in the menu of the app's icon. Android keeps the newest ones. */
    fun addToIconMenu(context: Context, id: RemoteId, name: String) =
        inBackground("add shortcut") { addNow(context, id, name) }

    internal fun addNow(context: Context, id: RemoteId, name: String) {
        ShortcutManagerCompat.pushDynamicShortcut(context, build(context, id, name))
    }

    /** Asks the home screen to add this remote. False when it cannot. */
    suspend fun pin(context: Context, id: RemoteId, name: String): Boolean = withContext(lane) {
        guard("pin shortcut", onError = {}) {
            ShortcutManagerCompat.isRequestPinShortcutSupported(context) &&
                ShortcutManagerCompat.requestPinShortcut(context, build(context, id, name), null)
        } ?: false
    }

    private fun inBackground(action: String, block: () -> Unit) {
        scope.launch { guard(action, onError = {}) { block() } }
    }

    private fun shortcutId(id: RemoteId) = "remote_$id"

    private fun build(context: Context, id: RemoteId, name: String) = ShortcutInfoCompat
        .Builder(context, shortcutId(id))
        .setShortLabel(name)
        .setIcon(IconCompat.createWithAdaptiveBitmap(letterIcon(context, name)))
        .setIntent(openIntent(context, id))
        .build()

    /** The first letter of the name, on the color of the app's icon. */
    private fun letterIcon(context: Context, name: String): Bitmap {
        val bitmap = createBitmap(ICON_PX, ICON_PX)
        val canvas = Canvas(bitmap)
        canvas.drawColor(context.getColor(R.color.launcher_background))
        val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = context.getColor(R.color.launcher_foreground)
                textSize = ICON_PX / 3f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
        val letter = name.substring(0, name.offsetByCodePoints(0, 1)).uppercase()
        val bounds = Rect().also { paint.getTextBounds(letter, 0, letter.length, it) }
        canvas.drawText(letter, ICON_PX / 2f, ICON_PX / 2f - bounds.exactCenterY(), paint)
        return bitmap
    }
}
