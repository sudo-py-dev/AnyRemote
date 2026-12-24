package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.components.BackKey
import com.anyremote.remote.ui.components.DPad
import com.anyremote.remote.ui.components.HomeKey
import com.anyremote.remote.ui.components.MenuKey
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.components.TextKey
import com.anyremote.remote.ui.theme.Space

@Composable
fun ProjectorLayout(onKey: (RemoteKey) -> Unit) {
    val sideways = isSideways()
    RemoteParts({
        if (!sideways) PowerKey({ onKey(RemoteKey.POWER) }, Modifier.align(Alignment.Start))
        DPad(onKey)
    }) {
        if (sideways) PowerKey({ onKey(RemoteKey.POWER) })
        KeyRow {
            BackKey(onKey)
            HomeKey(onKey)
            MenuKey(onKey)
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m)) {
            TextKey(
                stringResource(R.string.focus_minus),
                { onKey(RemoteKey.FOCUS_DOWN) },
                Modifier.weight(1f),
                repeat = true
            )
            TextKey(
                stringResource(R.string.focus_plus),
                { onKey(RemoteKey.FOCUS_UP) },
                Modifier.weight(1f),
                repeat = true
            )
        }
    }
}
