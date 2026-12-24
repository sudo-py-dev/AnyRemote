package com.anyremote.remote.ui.helpers

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.anyremote.remote.ui.theme.Motion

/** A key gets a little smaller while a finger is on it, like a real one. */
@Composable
internal fun Modifier.pressScale(interactions: InteractionSource): Modifier {
    val pressed by interactions.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) Motion.PRESSED_SCALE else 1f,
            animationSpec = tween(Motion.SMALL_MS),
            label = "Press"
        )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
