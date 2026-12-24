package com.anyremote.remote.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.anyremote.remote.R
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.RemoteName
import com.anyremote.remote.data.limitCodePoints
import com.anyremote.remote.service.SavedRemotes
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.AppChip
import com.anyremote.remote.ui.components.AppTextButton
import com.anyremote.remote.ui.components.AppTextField
import com.anyremote.remote.ui.components.BackTopBar
import com.anyremote.remote.ui.helpers.defaultName
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
fun EditRemoteScreen(remote: CatalogRemote, onDone: () -> Unit) {
    val context = LocalContext.current
    val defaultName = remember(remote) { remote.defaultName(context) }
    val before = remember { SavedRemotes.remotes.value.firstOrNull { it.id == remote.id }?.name ?: defaultName }
    EditRemoteForm(before, defaultName, onDone) { name ->
        SavedRemotes.rename(context, remote.id, name)
        onDone()
    }
}

@Composable
internal fun EditRemoteForm(before: String, defaultName: String, onBack: () -> Unit, onSave: (String) -> Unit) {
    val (name, setName) = rememberSaveable { mutableStateOf(before) }
    val (missing, setMissing) = rememberSaveable { mutableStateOf(false) }
    val (asking, setAsking) = rememberSaveable { mutableStateOf(false) }
    val changed = name.trim() != before
    val leave = { if (changed) setAsking(true) else onBack() }
    val change: (String) -> Unit = {
        setName(it.limitCodePoints(RemoteName.MAX_LENGTH))
        setMissing(false)
    }
    val save = { if (RemoteName.isValid(name)) onSave(name.trim()) else setMissing(true) }
    BackHandler(enabled = changed, onBack = leave)

    Scaffold(topBar = { BackTopBar(stringResource(R.string.edit_remote), leave) }) { edges ->
        Column(
            Modifier.fillMaxSize().padding(edges).imePadding().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.widthIn(max = Size.contentMax).fillMaxWidth().padding(Space.l),
                Arrangement.spacedBy(Space.l)
            ) {
                AppTextField(
                    name,
                    change,
                    stringResource(R.string.remote_name_label),
                    Modifier.fillMaxWidth(),
                    hint = stringResource(if (missing) R.string.name_missing else R.string.name_example),
                    isError = missing,
                    keyboard =
                        KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                    onDone = save
                )
                NameIdeas(name, defaultName, change)
                AppButton(stringResource(R.string.save), save, Modifier.fillMaxWidth())
            }
        }
    }
    if (asking) DiscardDialog(onKeep = { setAsking(false) }, onDiscard = onBack)
}

private val places =
    listOf(
        R.string.location_living_room,
        R.string.location_bedroom,
        R.string.location_study_room,
        R.string.location_dining_room,
        R.string.location_office
    )

@Composable
private fun NameIdeas(name: String, defaultName: String, onPick: (String) -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        Text(
            stringResource(R.string.quick_rename_section),
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall
        )
        FlowRow(Modifier, Arrangement.spacedBy(Space.s), Arrangement.spacedBy(Space.s)) {
            (listOf(defaultName) + places.map { stringResource(it) }).forEach { idea ->
                AppChip(idea, name == idea, { onPick(idea) })
            }
        }
    }

@Composable
internal fun DiscardDialog(onKeep: () -> Unit, onDiscard: () -> Unit) = AlertDialog(
    onDismissRequest = onKeep,
    title = { Text(stringResource(R.string.discard_title)) },
    text = { Text(stringResource(R.string.discard_text)) },
    confirmButton = { AppTextButton(stringResource(R.string.discard), onDiscard, danger = true) },
    dismissButton = { AppTextButton(stringResource(R.string.cancel), onKeep) }
)
