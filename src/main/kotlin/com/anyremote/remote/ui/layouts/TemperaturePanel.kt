package com.anyremote.remote.ui.layouts

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.Dp
import com.anyremote.remote.R
import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.components.IconKey
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Space

/** In large text the number is alone above its keys, because the dial has no room for it. */
private const val DIAL_MAX_FONT_SCALE = 1.3f

@Composable
internal fun TemperaturePanel(state: AcState, protocol: AcProtocol, dial: Dp, onChange: (AcState) -> Unit) {
    val limits = protocol.minTemp..protocol.maxTemp
    Surface(
        Modifier.fillMaxWidth(),
        MaterialTheme.shapes.large,
        MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            Modifier.padding(Space.l),
            Arrangement.spacedBy(Space.m),
            Alignment.CenterHorizontally
        ) {
            if (LocalDensity.current.fontScale <= DIAL_MAX_FONT_SCALE) {
                ThermostatDial(state, limits, dial) { TemperatureText(state) }
            } else {
                TemperatureText(state)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xl)) {
                StepKey(state, -1, limits, R.drawable.ic_remove, stringResource(R.string.cd_temp_down), onChange)
                PowerKey({ onChange(state.copy(power = !state.power)) }, active = state.power)
                StepKey(state, 1, limits, R.drawable.ic_add, stringResource(R.string.cd_temp_up), onChange)
            }
        }
    }
}

@Composable
private fun StepKey(
    state: AcState,
    step: Int,
    limits: IntRange,
    @DrawableRes icon: Int,
    label: String,
    onChange: (AcState) -> Unit
) = IconKey(
    icon,
    label,
    { onChange(state.copy(temp = state.temp + step)) },
    enabled = state.power && state.temp + step in limits,
    repeat = true
)

@Composable
private fun TemperatureText(state: AcState) {
    val scheme = MaterialTheme.colorScheme
    val mode = stringResource(modeLabel(state.mode))
    val speed = stringResource(speedLabel(state.speed))
    val off = stringResource(R.string.off_word)
    val spoken = if (state.power) stringResource(R.string.ac_spoken, state.temp, mode, speed) else off
    Column(
        Modifier.clearAndSetSemantics {
            contentDescription = spoken
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (state.power) mode else off,
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge
        )
        Text(
            stringResource(R.string.ac_degrees, state.temp),
            color = if (state.power) scheme.onSurface else scheme.onSurfaceVariant,
            style = MaterialTheme.typography.headlineLarge
        )
        if (state.power) {
            Text(speed, color = scheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        }
    }
}
