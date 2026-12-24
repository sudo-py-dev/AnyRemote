package com.anyremote.remote.ui.layouts

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.anyremote.remote.R
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.helpers.icon

/** What can be on or off. [key] is its name in the acOptions of remote.json. */
internal enum class AcToggle(
    val key: String,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
    val isOn: (AcState) -> Boolean,
    val toggle: (AcState) -> AcState
) {
    TURBO("turbo", R.drawable.ic_bolt, R.string.ac_label_turbo, { it.turbo }, { it.copy(turbo = !it.turbo) }),
    ECO("eco", R.drawable.ic_eco, R.string.ac_label_eco, { it.eco }, { it.copy(eco = !it.eco) }),
    LIGHT("light", R.drawable.ic_lightbulb, R.string.ac_label_light, { it.light }, { it.copy(light = !it.light) }),
    SWING_H(
        "swing_h",
        R.drawable.ic_swap_horiz,
        R.string.ac_label_swing_h,
        { it.swingH },
        { it.copy(swingH = !it.swingH) }
    ),
    TEMP_DISPLAY(
        "temp_display",
        R.drawable.ic_device_thermostat,
        R.string.ac_label_temp_display,
        { it.tempDisplay },
        { it.copy(tempDisplay = !it.tempDisplay) }
    )
}

@DrawableRes
internal fun modeIcon(mode: String): Int = when (mode) {
    "MC" -> R.drawable.ic_ac_unit
    "MH" -> R.drawable.ic_sunny
    "MD" -> R.drawable.ic_water_drop
    "MV" -> R.drawable.ic_air
    else -> R.drawable.ic_autorenew
}

@StringRes
internal fun modeLabel(mode: String): Int = when (mode) {
    "MC" -> R.string.ac_mode_cool
    "MH" -> R.string.ac_mode_heat
    "MD" -> R.string.ac_mode_dry
    "MV" -> R.string.ac_mode_fan
    else -> R.string.ac_mode_auto
}

@StringRes
internal fun speedLabel(speed: String): Int = when (speed) {
    "SA" -> R.string.ac_wind_auto
    "SL" -> R.string.ac_wind_low
    "SM" -> R.string.ac_wind_medium
    else -> R.string.ac_wind_high
}
