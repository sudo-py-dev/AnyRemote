package com.anyremote.remote.ui.screens

import android.content.Context
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.R
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.SavedRemote
import com.anyremote.remote.ir.IRTransmitter
import com.anyremote.remote.service.AppSettings
import com.anyremote.remote.service.SavedRemotes
import com.anyremote.remote.service.ShortcutHelper
import com.anyremote.remote.ui.helpers.defaultName
import com.anyremote.remote.update.UpdateState
import com.anyremote.remote.update.Updates
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.launch

/** A saved remote with the name the person sees. */
data class HomeRemote(val remote: CatalogRemote, val name: String)

internal fun homeRemotes(saved: List<SavedRemote>, catalog: Catalog, context: Context, locale: Locale) = saved
    .mapNotNull { item ->
        val remote = catalog.find(item.id) ?: return@mapNotNull null
        HomeRemote(remote, item.name ?: remote.defaultName(context))
    }
    .sortedWith(compareBy(Collator.getInstance(locale)) { it.name })

@Composable
fun DashboardScreen(
    catalog: Catalog,
    onAdd: () -> Unit,
    onOpen: (RemoteId) -> Unit,
    onRename: (RemoteId) -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val saved by SavedRemotes.remotes.collectAsStateWithLifecycle()
    val settings by AppSettings.state.collectAsStateWithLifecycle()
    val update by Updates.state.collectAsStateWithLifecycle()
    val remotes = remember(saved, catalog, locale) { homeRemotes(saved, catalog, context, locale) }
    val (optionsFor, setOptionsFor) = rememberSaveable { mutableStateOf<String?>(null) }
    // The removed remote waiting for Undo. Saveable, so turning the phone or Android closing
    // the app does not take the Undo away after the remote is already gone.
    val (pendingUndo, setPendingUndo) = rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removed = stringResource(R.string.remote_removed)
    val undo = stringResource(R.string.undo)
    val shortcutFailed = stringResource(R.string.shortcut_failed)
    val linkFailed = stringResource(R.string.about_link_error)
    LaunchedEffect(Unit) { Updates.checkQuietly(context) }

    LaunchedEffect(pendingUndo) {
        val id = pendingUndo?.let(RemoteId::parse) ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(removed, undo, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) SavedRemotes.save(context, id)
        setPendingUndo(null)
    }

    fun say(text: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(text)
        }
    }

    HomeContent(
        remotes,
        notice = {
            if (!settings.irNoticeSeen && remember { !IRTransmitter.hasEmitter(context) }) {
                NoEmitterCard { AppSettings.change(context) { it.copy(irNoticeSeen = true) } }
            }
            val available = update as? UpdateState.Available
            if (available != null && !available.hidden) {
                UpdateCard(
                    available.release,
                    onDownload = { if (!openLink(context, available.release.link)) say(linkFailed) },
                    onLater = { Updates.later(context, available.release) }
                )
            }
        },
        snackbar = snackbar,
        onAdd = onAdd,
        onOpen = { onOpen(it.remote.id) },
        onOptions = { setOptionsFor(it.remote.id.toString()) },
        onSettings = onSettings
    )

    remotes.firstOrNull { it.remote.id.toString() == optionsFor }?.let { item ->
        val id = item.remote.id
        RemoteOptionsSheet(
            item,
            onDismiss = { setOptionsFor(null) },
            onRename = { onRename(id) },
            onPin = { scope.launch { if (!ShortcutHelper.pin(context, id, item.name)) say(shortcutFailed) } },
            onRemove = {
                SavedRemotes.remove(context, id)
                setPendingUndo(id.toString())
            }
        )
    }
}
