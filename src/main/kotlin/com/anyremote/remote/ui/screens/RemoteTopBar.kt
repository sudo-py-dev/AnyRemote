package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.BackButton
import com.anyremote.remote.ui.components.BarTitle
import com.anyremote.remote.ui.components.ControlShape
import com.anyremote.remote.ui.helpers.rememberHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RemoteTopBar(
    name: String,
    isSaved: Boolean,
    onSaved: (Boolean) -> Unit,
    onRename: () -> Unit,
    onPin: () -> Unit,
    onBack: () -> Unit
) {
    val haptic = rememberHaptics()
    val (open, setOpen) = remember { mutableStateOf(false) }
    TopAppBar(
        title = { BarTitle(name) },
        navigationIcon = { BackButton(onBack) },
        actions = {
            IconButton({
                haptic.performHapticFeedback(
                    if (isSaved) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn
                )
                onSaved(!isSaved)
            }) {
                Icon(
                    painterResource(if (isSaved) R.drawable.ic_favorite_fill else R.drawable.ic_favorite),
                    stringResource(if (isSaved) R.string.remove_remote else R.string.save_remote),
                    tint = with(MaterialTheme.colorScheme) { if (isSaved) primary else onSurfaceVariant }
                )
            }
            if (isSaved) {
                Box {
                    IconButton({ setOpen(true) }) {
                        Icon(
                            painterResource(R.drawable.ic_more_vert),
                            stringResource(R.string.more_options_for, name)
                        )
                    }
                    DropdownMenu(open, { setOpen(false) }, shape = ControlShape) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.rename_remote)) },
                            onClick = {
                                setOpen(false)
                                onRename()
                            },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.pin_to_home)) },
                            onClick = {
                                setOpen(false)
                                onPin()
                            },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_keep), contentDescription = null) }
                        )
                    }
                }
            }
        }
    )
}
