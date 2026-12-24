package com.anyremote.remote.ui.layouts

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.components.IconKey
import com.anyremote.remote.ui.components.OptionKey
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.components.StatusCard
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.KeySize
import kotlinx.coroutines.launch

private enum class FanMode(@StringRes val label: Int, @DrawableRes val icon: Int) {
    NORMAL(R.string.fan_mode_normal, R.drawable.ic_air),
    NATURAL(R.string.fan_mode_natural, R.drawable.ic_forest),
    SLEEP(R.string.fan_mode_sleep, R.drawable.ic_bedtime)
    ;

    fun next() = entries[(ordinal + 1) % entries.size]
}

private const val MAX_SPEED = 4

/**
 * A fan never answers, so power, speed, mode and swing are only what the app sent. No key depends on
 * them: the fan may already be on. [onKey] says if the signal went out, and only then they change.
 */
@Composable
fun FanLayout(onKey: suspend (RemoteKey) -> Boolean) {
    val power = rememberSaveable { mutableStateOf(false) }
    val speed = rememberSaveable { mutableIntStateOf(1) }
    val swing = rememberSaveable { mutableStateOf(false) }
    val mode = rememberSaveable { mutableStateOf(FanMode.NORMAL) }
    val sending = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun send(key: RemoteKey, onSent: () -> Unit) {
        if (sending.value) return
        sending.value = true
        scope.launch {
            try {
                if (!onKey(key)) return@launch
                if (key != RemoteKey.POWER) power.value = true
                onSent()
            } finally {
                sending.value = false
            }
        }
    }

    val modeName = stringResource(mode.value.label)
    val swingName = stringResource(if (swing.value) R.string.on_word else R.string.off_word)
    RemoteColumn {
        StatusCard(
            title =
                if (power.value) {
                    stringResource(R.string.fan_speed_banner, speed.intValue)
                } else {
                    stringResource(R.string.fan_power_off_banner)
                },
            detail = if (power.value) stringResource(R.string.fan_status_banner, modeName, swingName) else null,
            active = power.value,
            icon = R.drawable.ic_wind_power
        )
        KeyRow {
            IconKey(
                R.drawable.ic_remove,
                stringResource(R.string.speed_minus),
                { send(RemoteKey.SPEED_DOWN) { speed.intValue = (speed.intValue - 1).coerceAtLeast(1) } },
                size = KeySize.large,
                enabled = !sending.value
            )
            PowerKey(
                { send(RemoteKey.POWER) { power.value = !power.value } },
                active = power.value,
                size = KeySize.power
            )
            IconKey(
                R.drawable.ic_add,
                stringResource(R.string.speed_plus),
                { send(RemoteKey.SPEED_UP) { speed.intValue = (speed.intValue + 1).coerceAtMost(MAX_SPEED) } },
                size = KeySize.large,
                enabled = !sending.value
            )
        }
        KeyRow {
            OptionKey(
                R.drawable.ic_compare_arrows,
                stringResource(R.string.oscillate),
                power.value && swing.value,
                { send(RemoteKey.OSCILLATE) { swing.value = !swing.value } },
                enabled = !sending.value
            )
            OptionKey(
                mode.value.icon,
                modeName,
                power.value && mode.value != FanMode.NORMAL,
                { send(RemoteKey.MODE) { mode.value = mode.value.next() } },
                enabled = !sending.value
            )
        }
    }
}
