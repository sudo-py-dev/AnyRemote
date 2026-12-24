package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Size

/** An icon in a round spot of color. Only decoration, so it has no spoken name. */
@Composable
fun Badge(@DrawableRes icon: Int, size: Dp = Size.badge) = Box(
    Modifier.size(size).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
    Alignment.Center
) {
    Icon(
        painterResource(icon),
        contentDescription = null,
        Modifier.size(if (size > Size.badge) Size.iconLarge else Size.icon),
        MaterialTheme.colorScheme.onSecondaryContainer
    )
}
