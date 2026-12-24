package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

/** Every remote with keys: groups below each other, in the middle, the same space between them. */
@Composable
internal fun RemoteColumn(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth(),
    Arrangement.spacedBy(Space.xl),
    Alignment.CenterHorizontally,
    content
)

/** A phone on its side has no room for a whole remote in one column. */
@Composable
internal fun isSideways(): Boolean =
    with(LocalWindowInfo.current.containerDpSize) { height < Size.lowWindow && width >= Size.lowWindow }

/** Two groups of keys: below each other, or side by side when the phone is on its side. */
@Composable
internal fun RemoteParts(first: @Composable ColumnScope.() -> Unit, second: @Composable ColumnScope.() -> Unit) =
    if (isSideways()) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.xxl), Alignment.Top) {
            listOf(first, second).forEach { part -> Box(Modifier.weight(1f)) { RemoteColumn(part) } }
        }
    } else {
        RemoteColumn {
            first()
            second()
        }
    }

@Composable
internal fun KeyRow(content: @Composable () -> Unit) =
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly, Alignment.CenterVertically) { content() }
