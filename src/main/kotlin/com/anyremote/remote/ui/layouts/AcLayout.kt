package com.anyremote.remote.ui.layouts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anyremote.remote.R
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.components.*
import kotlin.math.cos
import kotlin.math.sin

/** On/off AC features. [key] matches the option names in remote.json's acOptions. */
private enum class AcToggle(
    val key: String,
    val icon: ImageVector,
    val label: Int,
    val isOn: (AcState) -> Boolean,
    val toggle: (AcState) -> AcState,
) {
    TURBO(
        "turbo",
        Icons.Default.FlashOn,
        R.string.ac_label_turbo,
        { it.turbo },
        { it.copy(turbo = !it.turbo) },
    ),
    ECO("eco", Icons.Default.Eco, R.string.ac_label_eco, { it.eco }, { it.copy(eco = !it.eco) }),
    LIGHT(
        "light",
        Icons.Default.Lightbulb,
        R.string.ac_label_light,
        { it.light },
        { it.copy(light = !it.light) },
    ),
    SWING_H(
        "swing_h",
        Icons.Default.SwapHoriz,
        R.string.ac_label_swing_h,
        { it.swingH },
        { it.copy(swingH = !it.swingH) },
    ),
    TEMP_DISPLAY(
        "temp_display",
        Icons.Default.DeviceThermostat,
        R.string.ac_label_temp_display,
        { it.tempDisplay },
        { it.copy(tempDisplay = !it.tempDisplay) },
    ),
}

private val modes = listOf("MC", "MH", "MD", "MV", "MA")
private val speeds = listOf("SA", "SL", "SM", "SH")

private fun modeIcon(mode: String): ImageVector =
    when (mode) {
        "MC" -> Icons.Default.AcUnit
        "MH" -> Icons.Default.WbSunny
        "MD" -> Icons.Default.WaterDrop
        "MV" -> Icons.Default.Air
        else -> Icons.Default.Autorenew
    }

private fun modeLabel(mode: String): Int =
    when (mode) {
        "MC" -> R.string.ac_mode_cool
        "MH" -> R.string.ac_mode_heat
        "MD" -> R.string.ac_mode_dry
        "MV" -> R.string.ac_mode_fan
        else -> R.string.ac_mode_auto
    }

private fun speedLabel(speed: String): Int =
    when (speed) {
        "SA" -> R.string.ac_wind_auto
        "SL" -> R.string.ac_wind_low
        "SM" -> R.string.ac_wind_medium
        else -> R.string.ac_wind_high
    }

@Composable
fun AcLayout(
    state: AcState,
    onChange: (AcState) -> Unit,
    protocol: AcProtocol = AcProtocol.GREE,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        val twoColumns = maxWidth >= 660.dp
        val dialSize = if (maxHeight < 620.dp) 128.dp else 152.dp
        val contentModifier =
            Modifier.widthIn(max = if (twoColumns) 880.dp else 540.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        if (twoColumns) {
            Row(contentModifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TemperaturePanel(state, protocol, dialSize, onChange, Modifier.weight(2f))
                AcControls(state, protocol, onChange, Modifier.weight(3f))
            }
        } else {
            Column(contentModifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TemperaturePanel(state, protocol, dialSize, onChange)
                AcControls(state, protocol, onChange)
            }
        }
    }
}

@Composable
private fun TemperaturePanel(
    state: AcState,
    protocol: AcProtocol,
    dialSize: Dp,
    onChange: (AcState) -> Unit,
    modifier: Modifier = Modifier,
) {
    fun setTemp(delta: Int) {
        val temp = (state.temp + delta).coerceIn(protocol.minTemp, protocol.maxTemp)
        if (temp != state.temp) onChange(state.copy(temp = temp))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        BoxWithConstraints(Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
            val useDial = maxWidth >= dialSize + 116.dp && LocalDensity.current.fontScale <= 1.25f
            if (useDial) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ThermostatDial(state, protocol.minTemp, protocol.maxTemp, dialSize)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PowerKey(
                            onClick = { onChange(state.copy(power = !state.power)) },
                            active = state.power,
                            size = 56.dp,
                        )
                        TemperatureKeys(state, protocol, ::setTemp)
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TemperatureReadout(state, showDial = false)
                    TemperatureKeys(
                        state,
                        protocol,
                        ::setTemp,
                        onTogglePower = { onChange(state.copy(power = !state.power)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TemperatureKeys(
    state: AcState,
    protocol: AcProtocol,
    onAdjust: (Int) -> Unit,
    onTogglePower: (() -> Unit)? = null,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconKey(
            Icons.Default.Remove,
            stringResource(R.string.cd_temp_down),
            { onAdjust(-1) },
            size = 48.dp,
            enabled = state.power && state.temp > protocol.minTemp,
            repeatOnHold = true,
        )
        if (onTogglePower != null) PowerKey(onTogglePower, active = state.power, size = 56.dp)
        IconKey(
            Icons.Default.Add,
            stringResource(R.string.cd_temp_up),
            { onAdjust(1) },
            size = 48.dp,
            enabled = state.power && state.temp < protocol.maxTemp,
            repeatOnHold = true,
        )
    }
}

@Composable
private fun AcControls(
    state: AcState,
    protocol: AcProtocol,
    onChange: (AcState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModePanel(state, onChange)
        WindPanel(state, protocol, onChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModePanel(state: AcState, onChange: (AcState) -> Unit) {
    RemoteSection(title = stringResource(R.string.ac_label_mode)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val fontScale = density.fontScale.coerceAtLeast(1f)
            val modeColumns = (maxWidth.value / (52 * fontScale)).toInt().coerceIn(1, modes.size)
            val modeWidth =
                Modifier.width(with(density) { (constraints.maxWidth / modeColumns).toDp() })
            val power = state.power
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                maxItemsInEachRow = modeColumns,
            ) {
                modes.forEach { mode ->
                    OptionKey(
                        icon = modeIcon(mode),
                        label = stringResource(modeLabel(mode)),
                        selected = power && state.mode == mode,
                        enabled = power,
                        onClick = { onChange(state.copy(mode = mode)) },
                        modifier = modeWidth,
                        size = 48.dp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WindPanel(state: AcState, protocol: AcProtocol, onChange: (AcState) -> Unit) {
    val power = state.power
    val hasAirflow = protocol != AcProtocol.AMCOR
    val electra = protocol == AcProtocol.ELECTRA
    val options =
        if (electra) listOf(AcToggle.TURBO, AcToggle.SWING_H)
        else AcToggle.entries.filter { RemoteDatabase.hasAcOption(it.key) }
    val hasSweep =
        electra || RemoteDatabase.hasAcOption("wind_model") || RemoteDatabase.hasAcOption("swing")

    RemoteSection(
        title = stringResource(if (hasAirflow) R.string.airflow else R.string.ac_label_speed)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val fontScale = density.fontScale.coerceAtLeast(1f)
            val featureColumns = (maxWidth.value / (64 * fontScale)).toInt().coerceIn(1, 4)
            // Round down so the last key fits even at fractional screen densities.
            val featureWidth =
                Modifier.width(with(density) { (constraints.maxWidth / featureColumns).toDp() })
            val speedColumns =
                when {
                    maxWidth.value >= 208 * fontScale -> 4
                    maxWidth.value >= 104 * fontScale -> 2
                    else -> 1
                }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasAirflow) {
                    Text(
                        stringResource(R.string.ac_label_speed),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                speeds.chunked(speedColumns).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        row.forEach { speed ->
                            val selected = power && state.speed == speed
                            val scheme = MaterialTheme.colorScheme
                            RemoteButton(
                                onClick = { onChange(state.copy(speed = speed)) },
                                modifier =
                                    Modifier.weight(1f).heightIn(min = 48.dp).semantics {
                                        this.selected = selected
                                    },
                                enabled = power,
                                containerColor =
                                    if (selected) scheme.primary
                                    else scheme.surfaceContainerHighest,
                                contentColor = if (selected) scheme.onPrimary else scheme.onSurface,
                            ) {
                                Text(
                                    stringResource(speedLabel(speed)),
                                    style = MaterialTheme.typography.labelLarge,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                if (hasAirflow) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(0.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        maxItemsInEachRow = featureColumns,
                    ) {
                        if (hasSweep) {
                            OptionKey(
                                icon = Icons.AutoMirrored.Filled.CompareArrows,
                                label = stringResource(R.string.ac_label_sweep),
                                selected = power && state.swing,
                                enabled = power,
                                onClick = { onChange(state.copy(swing = !state.swing)) },
                                modifier = featureWidth,
                                size = 48.dp,
                            )
                        }
                        val fixedVane = !state.swing && state.swingPosition > 0
                        if (!electra)
                            OptionKey(
                                icon = Icons.Default.SyncAlt,
                                label =
                                    stringResource(R.string.ac_label_direction) +
                                        if (fixedVane) " ${state.swingPosition}" else "",
                                selected = power && fixedVane,
                                enabled = power,
                                onClick = {
                                    onChange(
                                        state.copy(
                                            swing = false,
                                            swingPosition = state.swingPosition % 5 + 1,
                                        )
                                    )
                                },
                                modifier = featureWidth,
                                size = 48.dp,
                            )
                        options.forEach { option ->
                            OptionKey(
                                icon = option.icon,
                                label = stringResource(option.label),
                                selected = power && option.isOn(state),
                                enabled = power,
                                onClick = { onChange(option.toggle(state)) },
                                modifier = featureWidth,
                                size = 48.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Google Home–style dial: a 270° track whose arc fills with the set temperature. */
@Composable
private fun ThermostatDial(state: AcState, minTemp: Int, maxTemp: Int, diameter: Dp) {
    val scheme = MaterialTheme.colorScheme
    val power = state.power
    val fraction by
        animateFloatAsState(
            (state.temp - minTemp).toFloat() / (maxTemp - minTemp),
            animationSpec = tween(180),
            label = "dialFraction",
        )
    val trackColor = scheme.surfaceContainerHighest
    val arcColor = if (power) scheme.primary else scheme.outlineVariant
    Box(modifier = Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(
                trackColor,
                135f,
                270f,
                false,
                topLeft,
                arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            val sweep = 270f * fraction
            drawArc(
                arcColor,
                135f,
                sweep,
                false,
                topLeft,
                arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            // Thumb at the end of the arc.
            val angle = Math.toRadians((135f + sweep).toDouble())
            val r = arcSize.width / 2
            val center = Offset(size.width / 2, size.height / 2)
            val thumb =
                Offset(center.x + r * cos(angle).toFloat(), center.y + r * sin(angle).toFloat())
            drawCircle(scheme.surface, radius = stroke * 0.7f, center = thumb)
            drawCircle(arcColor, radius = stroke * 0.45f, center = thumb)
        }

        TemperatureReadout(state, showDial = true)
    }
}

@Composable
private fun TemperatureReadout(state: AcState, showDial: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val power = state.power
    val modeName = stringResource(modeLabel(state.mode))
    val speedName = stringResource(speedLabel(state.speed))
    val offLabel = stringResource(R.string.off_word)
    val spoken = if (power) "${state.temp} °C, $modeName, $speedName" else offLabel

    Column(
        modifier =
            Modifier.clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (power) modeName else offLabel,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            "${state.temp}°",
            style = MaterialTheme.typography.headlineLarge,
            color = if (power) scheme.onSurface else scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            if (power) speedName else "°C",
            style =
                if (showDial) MaterialTheme.typography.labelMedium
                else MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
