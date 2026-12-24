package com.anyremote.remote.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import com.anyremote.remote.ui.helpers.rememberHaptics
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

/** The letters at the side of a long list. The one that is shown now is marked. */
@Composable
internal fun AlphabetIndex(list: LazyListState, headers: Map<String, Int>) {
    val letters = remember(headers) { headers.keys.toList() }
    val pressed = remember { mutableStateOf<String?>(null) }
    val current = remember(list, headers) { derivedStateOf { pressed.value ?: letterAt(list, headers) } }
    val index = rememberLazyListState()
    val haptic = rememberHaptics()

    LaunchedEffect(list) {
        snapshotFlow { list.isScrollInProgress }.collect { if (it) pressed.value = null }
    }
    LaunchedEffect(index, letters) {
        snapshotFlow { current.value }.collect { letter -> index.show(letters.indexOf(letter)) }
    }

    LazyColumn(
        Modifier.width(Size.touchMin).fillMaxHeight().selectableGroup(),
        index,
        PaddingValues(vertical = Space.s),
        verticalArrangement = Arrangement.Center
    ) {
        items(letters, key = { it }) { letter ->
            val selected by remember(current, letter) { derivedStateOf { current.value == letter } }
            Letter(letter, selected) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                list.requestScrollToItem(headers.getValue(letter))
                pressed.value = letter
            }
        }
    }
}

/** At the end of the list the last letter counts, even when it never reaches the top. */
private fun letterAt(list: LazyListState, headers: Map<String, Int>): String? =
    if (list.canScrollBackward && !list.canScrollForward) {
        headers.keys.lastOrNull()
    } else {
        headers.entries.lastOrNull { it.value <= list.firstVisibleItemIndex }?.key
    }

/** Moves only when the letter is not on the screen, and never under the person's finger. */
private suspend fun LazyListState.show(place: Int) {
    if (place < 0 || isScrollInProgress) return
    val shown = layoutInfo.visibleItemsInfo
    val whole =
        shown.filter {
            it.offset >= layoutInfo.viewportStartOffset && it.offset + it.size <= layoutInfo.viewportEndOffset
        }
    if (shown.isEmpty() || whole.any { it.index == place }) return
    scrollToItem(if (place <= shown.first().index) place else (place - whole.size + 1).coerceAtLeast(0))
}

@Composable
private fun Letter(letter: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier.size(Size.touchMin).clip(CircleShape).selectable(selected, role = Role.Button, onClick = onClick),
        Alignment.Center
    ) {
        Box(
            Modifier.size(Size.iconLarge).background(
                if (selected) scheme.primaryContainer else Color.Transparent,
                CircleShape
            ),
            Alignment.Center
        ) {
            Text(
                letter,
                color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
