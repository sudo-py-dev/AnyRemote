package com.anyremote.remote.ui.layouts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Motion
import kotlin.math.cos
import kotlin.math.sin

private const val START_ANGLE = 135f
private const val FULL_SWEEP = 270f

/** Most of a circle, filled up to the temperature. It only shows: the keys below change it. */
@Composable
internal fun ThermostatDial(state: AcState, limits: IntRange, diameter: Dp, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val filled by
        animateFloatAsState(
            (state.temp - limits.first).toFloat() / (limits.last - limits.first),
            tween(Motion.SMALL_MS),
            label = "Dial"
        )
    val color = if (state.power) scheme.primary else scheme.outlineVariant
    Box(Modifier.size(diameter), Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = KeySize.dialStroke.toPx()
            val arc = size.copy(size.width - width * 2, size.height - width * 2)
            val corner = Offset(width, width)
            val stroke = Stroke(width, cap = StrokeCap.Round)
            val sweep = FULL_SWEEP * filled
            drawArc(scheme.surfaceContainerHighest, START_ANGLE, FULL_SWEEP, false, corner, arc, style = stroke)
            drawArc(color, START_ANGLE, sweep, false, corner, arc, style = stroke)
            val angle = Math.toRadians((START_ANGLE + sweep).toDouble())
            val radius = arc.width / 2
            val thumb = center + Offset(radius * cos(angle).toFloat(), radius * sin(angle).toFloat())
            drawCircle(scheme.surface, width, thumb)
            drawCircle(color, width / 2, thumb)
        }
        content()
    }
}
