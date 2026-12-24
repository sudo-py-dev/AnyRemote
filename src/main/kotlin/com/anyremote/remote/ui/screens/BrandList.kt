package com.anyremote.remote.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.anyremote.remote.R
import com.anyremote.remote.data.Brand
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space
import java.util.Locale

/** All brands by letter, with the letters at the side to jump to. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BrandList(brands: List<Brand>, onPick: (Brand) -> Unit) {
    val list = rememberLazyListState()
    val groups = remember(brands) { brands.groupBy { it.nameEn.take(1).uppercase(Locale.ROOT) } }
    val headers = remember(groups) { headerPlaces(groups) }
    Row(Modifier.widthIn(max = Size.contentMax).fillMaxSize()) {
        LazyColumn(Modifier.weight(1f).fillMaxHeight(), list, PaddingValues(bottom = Space.xl)) {
            groups.forEach { (letter, group) ->
                stickyHeader(key = letter, contentType = "letter") { LetterHeader(letter) }
                items(group, key = { it.id }, contentType = { "brand" }) { BrandRow(it, onPick) }
            }
        }
        if (groups.size > 1) AlphabetIndex(list, headers)
    }
}

/** The place of each letter in the list, counted with the rows and letters before it. */
internal fun headerPlaces(groups: Map<String, List<Brand>>): Map<String, Int> {
    val places = groups.values.runningFold(0) { place, group -> place + 1 + group.size }
    return groups.keys.zip(places).toMap()
}

@Composable
private fun LetterHeader(letter: String) = Text(
    letter,
    Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .semantics { heading() }
        .padding(start = Space.l, top = Space.m, bottom = Space.xs),
    color = MaterialTheme.colorScheme.primary,
    style = MaterialTheme.typography.titleSmall
)

@Composable
internal fun BrandRow(brand: Brand, onPick: (Brand) -> Unit) = ListItem(
    onClick = { onPick(brand) },
    colors = settingsRowColors(),
    trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null) }
) {
    Text(brand.nameEn)
}
