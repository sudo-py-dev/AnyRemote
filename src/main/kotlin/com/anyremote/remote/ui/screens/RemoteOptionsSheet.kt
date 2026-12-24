package com.anyremote.remote.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.anyremote.remote.R
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Space

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RemoteOptionsSheet(
    item: HomeRemote,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onPin: () -> Unit,
    onRemove: () -> Unit
) = ModalBottomSheet(onDismiss) {
    RemoteOptions(item, {
        onDismiss()
        onRename()
    }, {
        onDismiss()
        onPin()
    }, {
        onDismiss()
        onRemove()
    })
}

@Composable
internal fun RemoteOptions(item: HomeRemote, onRename: () -> Unit, onPin: () -> Unit, onRemove: () -> Unit) =
    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = Space.xl)) {
        Text(
            item.name,
            Modifier.padding(horizontal = Space.l, vertical = Space.s).semantics { heading() },
            style = MaterialTheme.typography.titleLarge
        )
        SheetAction(R.drawable.ic_edit, stringResource(R.string.rename_remote), onRename)
        SheetAction(R.drawable.ic_keep, stringResource(R.string.pin_to_home), onPin)
        SheetAction(
            R.drawable.ic_delete,
            stringResource(R.string.remove_remote),
            onRemove,
            MaterialTheme.colorScheme.error
        )
    }

@Composable
private fun SheetAction(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.onSurface
) = ListItem(
    onClick = onClick,
    leadingContent = { Icon(painterResource(icon), contentDescription = null, tint = color) },
    colors = settingsRowColors()
) {
    Text(label, color = color)
}
