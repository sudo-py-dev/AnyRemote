package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.ControlShape
import com.anyremote.remote.ui.components.Message
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeContent(
    remotes: List<HomeRemote>,
    notice: @Composable () -> Unit,
    snackbar: SnackbarHostState,
    onAdd: () -> Unit,
    onOpen: (HomeRemote) -> Unit,
    onOptions: (HomeRemote) -> Unit,
    onSettings: () -> Unit
) = Scaffold(
    topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.app_name)) },
            actions = {
                IconButton(onSettings) {
                    Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                }
            }
        )
    },
    floatingActionButton = { if (remotes.isNotEmpty()) AddButton(onAdd) },
    snackbarHost = { SnackbarHost(snackbar) }
) { edges ->
    LazyVerticalGrid(
        GridCells.Adaptive(Size.tileMin),
        Modifier.fillMaxSize().padding(edges),
        // Kept across turning the phone and coming back, so the place in the list stays.
        state = rememberLazyGridState(),
        contentPadding = PaddingValues(Space.l, Space.s, Space.l, Size.underButton),
        verticalArrangement = Arrangement.spacedBy(Space.m),
        horizontalArrangement = Arrangement.spacedBy(Space.m)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.m)) { notice() }
        }
        if (remotes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Message(
                    R.drawable.ic_settings_remote,
                    stringResource(R.string.main_page_empty),
                    detail = stringResource(R.string.main_page_empty_subtitle),
                    tint = MaterialTheme.colorScheme.primary
                ) {
                    AppButton(stringResource(R.string.add_remote), onAdd, icon = R.drawable.ic_add)
                }
            }
        }
        items(remotes, key = { it.remote.id.toString() }) { item ->
            RemoteTile(item, Modifier.animateItem(), { onOpen(item) }, { onOptions(item) })
        }
    }
}

/** The name is on the icon, because Material hides the text of this button from a screen reader. */
@Composable
private fun AddButton(onAdd: () -> Unit) = ExtendedFloatingActionButton(
    text = { Text(stringResource(R.string.add_remote)) },
    icon = { Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add_remote)) },
    onClick = onAdd,
    shape = ControlShape,
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary
)
