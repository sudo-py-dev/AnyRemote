package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.components.ChipChoice
import com.anyremote.remote.ui.components.MuteKey
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.components.RemoteSection
import com.anyremote.remote.ui.components.StatusCard
import com.anyremote.remote.ui.components.VolumeKey
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.KeySize

private const val MAX_VOLUME = 30
private const val START_VOLUME = 15

/**
 * A receiver never answers, so power, volume and source are only what the app sent. No key depends
 * on them: the receiver may already be on. Any key except power means that it is on.
 */
@Composable
fun AudioLayout(onKey: (RemoteKey) -> Unit) {
    val power = rememberSaveable { mutableStateOf(false) }
    val source = rememberSaveable { mutableStateOf(RemoteKey.SOURCE_BLUETOOTH) }
    val volume = rememberSaveable { mutableIntStateOf(START_VOLUME) }
    val press: (RemoteKey) -> Unit = { key ->
        power.value = key != RemoteKey.POWER || !power.value
        if (key == RemoteKey.VOLUME_UP) volume.intValue = (volume.intValue + 1).coerceAtMost(MAX_VOLUME)
        if (key == RemoteKey.VOLUME_DOWN) volume.intValue = (volume.intValue - 1).coerceAtLeast(0)
        onKey(key)
    }
    val sources =
        listOf(
            RemoteKey.SOURCE_BLUETOOTH to stringResource(R.string.audio_source_bluetooth),
            RemoteKey.SOURCE_HDMI to stringResource(R.string.audio_source_hdmi),
            RemoteKey.SOURCE_OPTICAL to stringResource(R.string.audio_source_optical),
            RemoteKey.SOURCE_AUX to stringResource(R.string.audio_source_aux)
        )

    RemoteParts({
        StatusCard(
            title =
                if (power.value) {
                    stringResource(R.string.audio_volume_banner, volume.intValue)
                } else {
                    stringResource(R.string.audio_standby_banner)
                },
            detail =
                sources.firstOrNull { power.value && it.first == source.value }
                    ?.let { stringResource(R.string.audio_source_banner, it.second) },
            active = power.value,
            icon = R.drawable.ic_speaker
        )
        KeyRow {
            PowerKey({ press(RemoteKey.POWER) }, active = power.value, size = KeySize.large)
            VolumeKey(press)
            MuteKey(press, KeySize.large)
        }
    }) {
        RemoteSection(stringResource(R.string.cd_source)) {
            ChipChoice(sources, source.value.takeIf { power.value }) {
                source.value = it
                press(it)
            }
        }
    }
}
