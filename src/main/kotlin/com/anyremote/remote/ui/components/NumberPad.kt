package com.anyremote.remote.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Space

private val rows =
    listOf(
        listOf(RemoteKey.DIGIT_1, RemoteKey.DIGIT_2, RemoteKey.DIGIT_3),
        listOf(RemoteKey.DIGIT_4, RemoteKey.DIGIT_5, RemoteKey.DIGIT_6),
        listOf(RemoteKey.DIGIT_7, RemoteKey.DIGIT_8, RemoteKey.DIGIT_9),
        listOf(RemoteKey.DASH, RemoteKey.DIGIT_0, RemoteKey.BACKSPACE)
    )

internal val padKeys = rows.flatten().toSet()

/** 1, 2, 3 from left to right in every language. Keys the device does not have leave a gap. */
@Composable
internal fun NumberPad(onKey: (RemoteKey) -> Unit, keys: Set<RemoteKey> = padKeys) =
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m)) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m)) {
                    row.forEach { key ->
                        if (key in keys) PadKey(key, Modifier.weight(1f), onKey) else Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

@Composable
private fun PadKey(key: RemoteKey, modifier: Modifier, onKey: (RemoteKey) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val special = key == RemoteKey.DASH || key == RemoteKey.BACKSPACE
    RemoteButton(
        { onKey(key) },
        modifier.height(KeySize.normal),
        ControlShape,
        container = if (special) scheme.secondaryContainer else scheme.surfaceContainerHighest,
        contentColor = if (special) scheme.onSecondaryContainer else scheme.onSurface,
        repeat = key == RemoteKey.BACKSPACE
    ) {
        when (key) {
            RemoteKey.BACKSPACE ->
                Icon(painterResource(R.drawable.ic_backspace), stringResource(R.string.cd_backspace))

            RemoteKey.DASH -> Text("-", style = MaterialTheme.typography.headlineSmall)

            else -> Text("${key.ordinal}", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
