package com.anyremote.remote.ui.layouts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.anyremote.remote.ui.theme.KeySize
import kotlinx.coroutines.launch

private const val MAX_VOLUME = 30
private const val START_VOLUME = 15

/** What the app believes about the receiver. It changes only for a signal that really went out. */
internal data class AudioState(
    val power: Boolean = false,
    val volume: Int = START_VOLUME,
    val source: RemoteKey = RemoteKey.SOURCE_BLUETOOTH
)

/** The belief after [key] was sent. Any key except power means that the receiver is on. */
internal fun AudioState.afterSent(key: RemoteKey): AudioState = when (key) {
    RemoteKey.POWER -> copy(power = !power)

    RemoteKey.VOLUME_UP -> copy(power = true, volume = (volume + 1).coerceAtMost(MAX_VOLUME))

    RemoteKey.VOLUME_DOWN -> copy(power = true, volume = (volume - 1).coerceAtLeast(0))

    RemoteKey.SOURCE_BLUETOOTH, RemoteKey.SOURCE_HDMI, RemoteKey.SOURCE_OPTICAL, RemoteKey.SOURCE_AUX ->
        copy(power = true, source = key)

    else -> copy(power = true)
}

/**
 * A receiver never answers, so power, volume and source are only what the app sent. No key depends
 * on them: the receiver may already be on. [onKey] says if the signal went out, and only then
 * they change, so a failed send never flips the screen.
 */
@Composable
fun AudioLayout(onKey: suspend (RemoteKey) -> Boolean) {
    val power = rememberSaveable { mutableStateOf(false) }
    val source = rememberSaveable { mutableStateOf(RemoteKey.SOURCE_BLUETOOTH) }
    val volume = rememberSaveable { mutableIntStateOf(START_VOLUME) }
    val sending = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun press(key: RemoteKey) {
        if (sending.value) return
        sending.value = true
        scope.launch {
            try {
                if (!onKey(key)) return@launch
                val next = AudioState(power.value, volume.intValue, source.value).afterSent(key)
                power.value = next.power
                volume.intValue = next.volume
                source.value = next.source
            } finally {
                sending.value = false
            }
        }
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
            VolumeKey(::press)
            MuteKey(::press, KeySize.large)
        }
    }) {
        RemoteSection(stringResource(R.string.cd_source)) {
            ChipChoice(sources, source.value.takeIf { power.value }) { press(it) }
        }
    }
}
