package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

private enum class Arrow(
    val key: RemoteKey,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
    val place: Alignment
) {
    UP(RemoteKey.UP, R.drawable.ic_keyboard_arrow_up, R.string.cd_up, Alignment.TopCenter),
    DOWN(RemoteKey.DOWN, R.drawable.ic_keyboard_arrow_down, R.string.cd_down, Alignment.BottomCenter),
    LEFT(RemoteKey.LEFT, R.drawable.ic_keyboard_arrow_left, R.string.cd_left, AbsoluteAlignment.CenterLeft),
    RIGHT(RemoteKey.RIGHT, R.drawable.ic_keyboard_arrow_right, R.string.cd_right, AbsoluteAlignment.CenterRight)
}

private const val ARROW_PART = 0.3f
private const val OK_PART = 0.38f

/** Four arrows around OK. Left stays left in every language, because it moves on the TV. */
@Composable
fun DPad(onKey: (RemoteKey) -> Unit, modifier: Modifier = Modifier, size: Dp = KeySize.dpad) =
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val scheme = MaterialTheme.colorScheme
        Box(
            modifier.size(size).clip(CircleShape).background(scheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            Arrow.entries.forEach { arrow ->
                RemoteButton(
                    { onKey(arrow.key) },
                    Modifier.align(arrow.place).padding(Space.xs).size(size * ARROW_PART),
                    container = Color.Transparent,
                    contentColor = scheme.onSurfaceVariant,
                    repeat = true
                ) {
                    Icon(painterResource(arrow.icon), stringResource(arrow.label), Modifier.size(Size.iconLarge))
                }
            }
            RemoteButton(
                { onKey(RemoteKey.OK) },
                Modifier.size(size * OK_PART),
                container = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer
            ) {
                Text(stringResource(R.string.ok), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
