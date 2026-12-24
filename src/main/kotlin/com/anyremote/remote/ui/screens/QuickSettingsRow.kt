package com.anyremote.remote.ui.screens

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon as AndroidIcon
import android.os.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.quicksettings.RemoteTileService
import com.anyremote.remote.ui.components.AppTextButton

/** From Android 13 the app can ask for its tile. Before that, a dialog says how to add it. */
@Composable
internal fun QuickSettingsRow(say: (String) -> Unit) {
    val context = LocalContext.current
    val (showHow, setShowHow) = rememberSaveable { mutableStateOf(false) }
    val already = stringResource(R.string.quick_settings_added)
    SettingsRow(
        R.drawable.ic_dashboard_customize,
        stringResource(R.string.quick_settings_add),
        stringResource(R.string.quick_settings_summary),
        R.drawable.ic_add
    ) {
        askForTile(context, onAlready = { say(already) }, onFailed = { setShowHow(true) })
    }
    if (showHow) TileHelpDialog { setShowHow(false) }
}

private fun askForTile(context: Context, onAlready: () -> Unit, onFailed: () -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return onFailed()
    val statusBar = context.getSystemService(StatusBarManager::class.java) ?: return onFailed()
    statusBar.requestAddTileService(
        ComponentName(context, RemoteTileService::class.java),
        context.getString(R.string.app_name),
        AndroidIcon.createWithResource(context, R.drawable.ic_quick_settings_remote),
        context.mainExecutor
    ) { result ->
        when (result) {
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED,
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED
            -> Unit

            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> onAlready()

            else -> onFailed()
        }
    }
}

@Composable
internal fun TileHelpDialog(onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.quick_settings_add)) },
    text = { Text(stringResource(R.string.quick_settings_manual, stringResource(R.string.app_name))) },
    confirmButton = { AppTextButton(stringResource(R.string.ok), onDismiss) }
)
