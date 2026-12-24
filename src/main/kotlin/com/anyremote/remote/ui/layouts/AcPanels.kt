package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.components.EvenRows
import com.anyremote.remote.ui.components.OptionKey
import com.anyremote.remote.ui.components.RemoteSection
import com.anyremote.remote.ui.components.TextKey
import com.anyremote.remote.ui.helpers.icon

private const val VANE_PLACES = 5

/** More airflow keys than this go to a second row. */
private const val MOST_AIRFLOW = 4

@Composable
internal fun ModePanel(state: AcState, onChange: (AcState) -> Unit) =
    RemoteSection(stringResource(R.string.ac_label_mode)) {
        EvenRows(AcState.MODES.size) {
            AcState.MODES.forEach { mode ->
                OptionKey(
                    modeIcon(mode),
                    stringResource(modeLabel(mode)),
                    state.power && state.mode == mode,
                    { onChange(state.copy(mode = mode)) },
                    enabled = state.power
                )
            }
        }
    }

@Composable
internal fun FanSpeedPanel(state: AcState, onChange: (AcState) -> Unit) =
    RemoteSection(stringResource(R.string.ac_label_speed)) {
        EvenRows(AcState.SPEEDS.size) {
            AcState.SPEEDS.forEach { speed ->
                TextKey(
                    stringResource(speedLabel(speed)),
                    { onChange(state.copy(speed = speed)) },
                    Modifier.fillMaxWidth(),
                    selected = state.power && state.speed == speed,
                    enabled = state.power
                )
            }
        }
    }

@Composable
internal fun AirflowPanel(
    state: AcState,
    protocol: AcProtocol,
    hasOption: (String) -> Boolean,
    onChange: (AcState) -> Unit
) = RemoteSection(stringResource(R.string.airflow)) {
    val electra = protocol == AcProtocol.ELECTRA
    val toggles =
        if (electra) {
            listOf(AcToggle.TURBO, AcToggle.SWING_H)
        } else {
            AcToggle.entries.filter { hasOption(it.key) }
        }
    EvenRows(MOST_AIRFLOW) {
        if (electra || hasOption("wind_model") || hasOption("swing")) {
            OptionKey(
                R.drawable.ic_compare_arrows,
                stringResource(R.string.ac_label_sweep),
                state.power && state.swing,
                { onChange(state.copy(swing = !state.swing)) },
                enabled = state.power
            )
        }
        if (!electra) VaneKey(state, onChange)
        toggles.forEach { toggle ->
            OptionKey(
                toggle.icon,
                stringResource(toggle.label),
                state.power && toggle.isOn(state),
                { onChange(toggle.toggle(state)) },
                enabled = state.power
            )
        }
    }
}

/** Each press moves the air to the next of five places, and stops the sweep. */
@Composable
private fun VaneKey(state: AcState, onChange: (AcState) -> Unit) {
    val fixed = !state.swing && state.swingPosition > 0
    OptionKey(
        R.drawable.ic_sync_alt,
        if (fixed) {
            stringResource(R.string.ac_label_direction_at, state.swingPosition)
        } else {
            stringResource(R.string.ac_label_direction)
        },
        state.power && fixed,
        { onChange(state.copy(swing = false, swingPosition = state.swingPosition % VANE_PLACES + 1)) },
        enabled = state.power
    )
}
