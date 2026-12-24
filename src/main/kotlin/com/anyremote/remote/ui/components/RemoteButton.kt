package com.anyremote.remote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import com.anyremote.remote.ui.helpers.pressScale
import com.anyremote.remote.ui.helpers.rememberHaptics
import com.anyremote.remote.ui.theme.Fade
import com.anyremote.remote.ui.theme.Motion
import kotlinx.coroutines.delay

/**
 * One press of a key. With [repeat], volume or an arrow goes on while the finger stays, and lifting
 * the finger does not send one more.
 */
@Composable
internal fun Modifier.remoteKeyClick(
    onClick: () -> Unit,
    enabled: Boolean,
    repeat: Boolean,
    interactions: MutableInteractionSource
): Modifier {
    val haptic = rememberHaptics()
    val press by rememberUpdatedState {
        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        onClick()
    }
    val pressed by interactions.collectIsPressedAsState()
    val repeated = remember { mutableStateOf(false) }

    if (repeat && enabled) {
        LaunchedEffect(interactions) {
            interactions.interactions.collect { if (it is PressInteraction.Cancel) repeated.value = false }
        }
        LaunchedEffect(pressed) {
            if (!pressed) return@LaunchedEffect
            repeated.value = false
            delay(Motion.REPEAT_DELAY_MS)
            while (true) {
                repeated.value = true
                press()
                delay(Motion.REPEAT_INTERVAL_MS)
            }
        }
    }
    return clickable(interactions, LocalIndication.current, enabled, role = Role.Button) {
        if (repeated.value) repeated.value = false else press()
    }
}

/** The base of every key: one color, no border, and a little smaller while pressed. */
@Composable
fun RemoteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    repeat: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val interactions = remember { MutableInteractionSource() }
    val color by
        animateColorAsState(
            if (enabled) container else MaterialTheme.colorScheme.onSurface.copy(Fade.DISABLED_CONTAINER),
            tween(Motion.SMALL_MS),
            label = "Key color"
        )
    Box(
        modifier
            .pressScale(interactions)
            .clip(shape)
            .background(color)
            .remoteKeyClick(onClick, enabled, repeat, interactions),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (enabled) contentColor else contentColor.copy(Fade.DISABLED_CONTENT)
        ) {
            content()
        }
    }
}
