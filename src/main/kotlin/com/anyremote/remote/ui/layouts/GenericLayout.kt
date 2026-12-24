package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.components.TextKey
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Space

private val genericKeys =
    listOf(
        RemoteKey.TIMER to R.string.generic_timer,
        RemoteKey.MODE to R.string.generic_mode,
        RemoteKey.MENU to R.string.generic_menu,
        RemoteKey.SPEED_DOWN to R.string.generic_speed_minus,
        RemoteKey.SPEED_UP to R.string.generic_speed_plus,
        RemoteKey.MUTE to R.string.generic_mute
    )

/** For a device type the app does not know yet. */
@Composable
fun GenericLayout(onKey: (RemoteKey) -> Unit) = RemoteColumn {
    PowerKey({ onKey(RemoteKey.POWER) }, size = KeySize.power)
    genericKeys.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m)) {
            row.forEach { (key, label) -> TextKey(stringResource(label), { onKey(key) }, Modifier.weight(1f)) }
        }
    }
}
