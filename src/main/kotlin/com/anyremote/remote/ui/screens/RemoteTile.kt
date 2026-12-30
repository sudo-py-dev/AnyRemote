package com.anyremote.remote.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.Badge
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.helpers.localizedName
import com.anyremote.remote.ui.helpers.pressScale
import com.anyremote.remote.ui.helpers.rememberHaptics
import com.anyremote.remote.ui.theme.Space

/** One remote. A long press opens its options too, but the three dots are there for everyone. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RemoteTile(item: HomeRemote, modifier: Modifier, onOpen: () -> Unit, onOptions: () -> Unit) {
    val haptic = rememberHaptics()
    val interactions = remember { MutableInteractionSource() }
    // Named for this remote, so TalkBack does not read the same dots on every tile.
    val options = stringResource(R.string.more_options_for, item.name)
    Surface(
        modifier
            .fillMaxWidth()
            .pressScale(interactions)
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                interactions,
                LocalIndication.current,
                onLongClickLabel = options,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOptions()
                },
                onClick = onOpen
            ),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(Modifier.padding(start = Space.l, top = Space.m, bottom = Space.l, end = Space.xs)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Badge(item.remote.device.icon)
                IconButton(onOptions) { Icon(painterResource(R.drawable.ic_more_vert), options) }
            }
            Spacer(Modifier.height(Space.m))
            Text(
                item.name,
                Modifier.padding(end = Space.m),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                item.remote.device.localizedName(),
                Modifier.padding(end = Space.m),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
