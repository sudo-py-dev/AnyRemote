package com.anyremote.remote.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import com.anyremote.remote.ui.theme.Space

/**
 * Keys with the same width: up to [most] in a row, or fewer when the longest word needs the room. So
 * no word is cut in large text or in a language with long words. No key stays alone in the last row
 * if that can be helped.
 */
@Composable
internal fun EvenRows(most: Int, content: @Composable () -> Unit) = Layout(content) { keys, limits ->
    val gap = Space.s.roundToPx()
    val widest = keys.maxOfOrNull { it.maxIntrinsicWidth(Constraints.Infinity) } ?: 0
    val fitting = (minOf(most, keys.size) downTo 1).filter { it * widest + (it - 1) * gap <= limits.maxWidth }
    val columns = fitting.firstOrNull { keys.size % it != 1 } ?: fitting.firstOrNull() ?: 1
    val width = (limits.maxWidth - (columns - 1) * gap) / columns
    val rows = keys.map { it.measure(Constraints(maxWidth = width)) }.chunked(columns)
    val height = rows.sumOf { row -> row.maxOf { it.height } } + gap * (rows.size - 1).coerceAtLeast(0)
    layout(limits.maxWidth, height) {
        rows.fold(0) { y, row ->
            val start = (limits.maxWidth - row.size * width - (row.size - 1) * gap) / 2 // a short row is in the middle
            row.forEachIndexed { index, key ->
                key.placeRelative(start + index * (width + gap) + (width - key.width) / 2, y)
            }
            y + row.maxOf { it.height } + gap
        }
    }
}
