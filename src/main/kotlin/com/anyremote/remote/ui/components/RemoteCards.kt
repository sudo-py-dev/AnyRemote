package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.helpers.rememberHaptics
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

/** What the remote last told the device, such as the speed of a fan. */
@Composable
fun StatusCard(title: String, detail: String?, active: Boolean, @DrawableRes icon: Int) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        Modifier.fillMaxWidth(),
        MaterialTheme.shapes.large,
        color = if (active) scheme.primaryContainer else scheme.surfaceContainer,
        contentColor = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    ) {
        Row(
            Modifier.padding(horizontal = Space.xl, vertical = Space.l),
            Arrangement.spacedBy(Space.l),
            Alignment.CenterVertically
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(Size.iconLarge))
            Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Controls that belong together, on one card with a title. */
@Composable
fun RemoteSection(title: String, content: @Composable ColumnScope.() -> Unit) = Surface(
    Modifier.fillMaxWidth(),
    MaterialTheme.shapes.large,
    MaterialTheme.colorScheme.surfaceContainer
) {
    Column(Modifier.padding(Space.l), Arrangement.spacedBy(Space.m)) {
        Text(
            title,
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall
        )
        content()
    }
}

/** One of a few. Chips go to the next line, so no word is cut in large text. */
@Composable
fun <T> ChipChoice(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit) {
    val haptic = rememberHaptics()
    FlowRow(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.s), Arrangement.spacedBy(Space.s)) {
        options.forEach { (value, label) ->
            AppChip(
                label,
                value == selected,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(value)
                }
            )
        }
    }
}
