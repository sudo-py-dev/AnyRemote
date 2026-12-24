package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ir.RemoteKey.BACK
import com.anyremote.remote.ir.RemoteKey.CHANNEL_DOWN
import com.anyremote.remote.ir.RemoteKey.CHANNEL_UP
import com.anyremote.remote.ir.RemoteKey.DOWN
import com.anyremote.remote.ir.RemoteKey.FAN_SPEED
import com.anyremote.remote.ir.RemoteKey.HOME
import com.anyremote.remote.ir.RemoteKey.LEFT
import com.anyremote.remote.ir.RemoteKey.MENU
import com.anyremote.remote.ir.RemoteKey.MODE
import com.anyremote.remote.ir.RemoteKey.MUTE
import com.anyremote.remote.ir.RemoteKey.NEXT
import com.anyremote.remote.ir.RemoteKey.OK
import com.anyremote.remote.ir.RemoteKey.OSCILLATE
import com.anyremote.remote.ir.RemoteKey.PAUSE
import com.anyremote.remote.ir.RemoteKey.PLAY
import com.anyremote.remote.ir.RemoteKey.POWER
import com.anyremote.remote.ir.RemoteKey.PREVIOUS
import com.anyremote.remote.ir.RemoteKey.RIGHT
import com.anyremote.remote.ir.RemoteKey.SHUTTER
import com.anyremote.remote.ir.RemoteKey.SOURCE
import com.anyremote.remote.ir.RemoteKey.SPEED_DOWN
import com.anyremote.remote.ir.RemoteKey.SPEED_UP
import com.anyremote.remote.ir.RemoteKey.STOP
import com.anyremote.remote.ir.RemoteKey.TIMER
import com.anyremote.remote.ir.RemoteKey.UP
import com.anyremote.remote.ir.RemoteKey.VOLUME_DOWN
import com.anyremote.remote.ir.RemoteKey.VOLUME_UP
import com.anyremote.remote.ui.components.DPad
import com.anyremote.remote.ui.components.NumberPad
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.components.TextKey
import com.anyremote.remote.ui.components.padKeys
import com.anyremote.remote.ui.theme.Space

private val directions = listOf(UP, LEFT, OK, RIGHT, DOWN)

private val labels =
    mapOf(
        UP to R.string.cd_up,
        DOWN to R.string.cd_down,
        LEFT to R.string.cd_left,
        RIGHT to R.string.cd_right,
        OK to R.string.ok,
        MENU to R.string.cd_menu,
        HOME to R.string.cd_home,
        BACK to R.string.back,
        MUTE to R.string.cd_mute,
        VOLUME_DOWN to R.string.cd_volume_down,
        VOLUME_UP to R.string.cd_volume_up,
        CHANNEL_DOWN to R.string.cd_channel_down,
        CHANNEL_UP to R.string.cd_channel_up,
        SOURCE to R.string.cd_source,
        FAN_SPEED to R.string.button_fan_speed,
        SPEED_UP to R.string.speed_plus,
        SPEED_DOWN to R.string.speed_minus,
        OSCILLATE to R.string.oscillate,
        MODE to R.string.ac_label_mode,
        TIMER to R.string.generic_timer,
        SHUTTER to R.string.cd_shutter,
        PLAY to R.string.media_play,
        PAUSE to R.string.media_pause,
        STOP to R.string.media_stop,
        PREVIOUS to R.string.media_previous,
        NEXT to R.string.media_next
    )

private val repeating = setOf(VOLUME_DOWN, VOLUME_UP, CHANNEL_DOWN, CHANNEL_UP, UP, DOWN, LEFT, RIGHT)

private val groups =
    listOf(
        directions,
        listOf(HOME, BACK, MENU, MUTE, SOURCE),
        listOf(VOLUME_DOWN, VOLUME_UP),
        listOf(CHANNEL_DOWN, CHANNEL_UP),
        listOf(PLAY, PAUSE, STOP),
        listOf(PREVIOUS, NEXT),
        listOf(FAN_SPEED, SPEED_DOWN, SPEED_UP),
        listOf(MODE, OSCILLATE, TIMER),
        listOf(SHUTTER)
    )

/** A model with its own codes shows only the keys that it really has. */
@Composable
internal fun ModelRemoteLayout(keys: Set<RemoteKey>, onKey: (RemoteKey) -> Unit) {
    val hasPad = keys.containsAll(directions)
    if (hasPad) {
        val sideways = isSideways()
        RemoteParts({
            if (!sideways && POWER in keys) PowerKey({ onKey(POWER) })
            DPad(onKey)
        }) {
            if (sideways && POWER in keys) PowerKey({ onKey(POWER) })
            KeyGroups(keys - directions, onKey)
        }
    } else {
        RemoteColumn {
            if (POWER in keys) PowerKey({ onKey(POWER) })
            KeyGroups(keys, onKey)
        }
    }
}

@Composable
private fun KeyGroups(keys: Set<RemoteKey>, onKey: (RemoteKey) -> Unit) {
    groups
        .map { group -> group.filter { it in keys } }
        .filter { it.isNotEmpty() }
        .forEach { group ->
            FlowRow(
                Modifier.fillMaxWidth(),
                Arrangement.spacedBy(Space.s, Alignment.CenterHorizontally),
                Arrangement.spacedBy(Space.s)
            ) {
                group.forEach { key ->
                    TextKey(stringResource(labels.getValue(key)), { onKey(key) }, repeat = key in repeating)
                }
            }
        }
    if (keys.any { it in padKeys }) NumberPad(onKey, keys)
}
