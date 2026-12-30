package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.R
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IrResult
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.service.RemoteSignals
import com.anyremote.remote.service.SavedRemotes
import com.anyremote.remote.service.ShortcutHelper
import com.anyremote.remote.ui.helpers.defaultName
import com.anyremote.remote.ui.layouts.AcLayout
import com.anyremote.remote.ui.layouts.AudioLayout
import com.anyremote.remote.ui.layouts.CameraLayout
import com.anyremote.remote.ui.layouts.FanLayout
import com.anyremote.remote.ui.layouts.GenericLayout
import com.anyremote.remote.ui.layouts.ModelRemoteLayout
import com.anyremote.remote.ui.layouts.ProjectorLayout
import com.anyremote.remote.ui.layouts.TvLayout
import com.anyremote.remote.ui.layouts.isSideways
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space
import kotlinx.coroutines.launch

@Composable
fun RemoteControllerScreen(catalog: Catalog, remote: CatalogRemote, onRename: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val signals = remember(remote) { RemoteSignals(context, remote) }
    val snackbar = remember { SnackbarHostState() }
    val saved by SavedRemotes.remotes.collectAsStateWithLifecycle()
    val mine = saved.firstOrNull { it.id == remote.id }
    val name = mine?.name ?: remote.defaultName(context)
    val shortcutFailed = stringResource(R.string.shortcut_failed)
    val removed = stringResource(R.string.remote_removed)
    val undo = stringResource(R.string.undo)
    // Saveable, so turning the phone does not take the Undo away with the message.
    val (pendingUndo, setPendingUndo) = rememberSaveable { mutableStateOf(false) }
    val ac = remember { mutableStateOf(SavedRemotes.acState(context, remote.id) ?: AcState()) }

    LaunchedEffect(pendingUndo) {
        if (!pendingUndo) return@LaunchedEffect
        val result = snackbar.showSnackbar(removed, undo, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) SavedRemotes.save(context, remote.id)
        setPendingUndo(false)
    }

    LaunchedEffect(mine != null, name) {
        if (mine == null) return@LaunchedEffect
        SavedRemotes.setLastUsed(context, remote.id)
        ShortcutHelper.addToIconMenu(context, remote.id, name)
    }

    // Not waited for, so the next key goes out while the message is still on the screen.
    fun say(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }
    fun tell(result: IrResult) = result.message?.let { say(resources.getString(it)) }

    Scaffold(
        topBar = {
            RemoteTopBar(
                name,
                isSaved = mine != null,
                onSaved = {
                    if (it) {
                        SavedRemotes.save(context, remote.id)
                    } else {
                        SavedRemotes.remove(context, remote.id)
                        setPendingUndo(true)
                    }
                },
                onRename = onRename,
                onPin = {
                    scope.launch { if (!ShortcutHelper.pin(context, remote.id, name)) say(shortcutFailed) }
                },
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { edges ->
        if (remote.sendsAcState) {
            AcLayout(
                ac.value,
                onChange = { state ->
                    val before = ac.value
                    ac.value = state
                    scope.launch {
                        val result = signals.send(state)
                        // The air conditioner did not get it, so the screen must not say it did.
                        // It goes back to the last state really sent, not to a waiting state that
                        // a newer press already replaced. A replaced state is not a failure.
                        val failed = result != IrResult.SENT && result != IrResult.SUPERSEDED
                        if (failed && ac.value == state) {
                            ac.value = SavedRemotes.acState(context, remote.id) ?: before
                        }
                        tell(result)
                    }
                },
                Modifier.fillMaxSize().padding(edges),
                remote.acProtocol,
                catalog::hasAcOption
            )
        } else {
            KeysPage(remote, Modifier.padding(edges)) { key -> signals.send(key).also(::tell) == IrResult.SENT }
        }
    }
}

/** Every remote with single keys. [send] says if the signal went out. */
@Composable
internal fun KeysPage(remote: CatalogRemote, modifier: Modifier = Modifier, send: suspend (RemoteKey) -> Boolean) {
    val scope = rememberCoroutineScope()
    val onKey: (RemoteKey) -> Unit = { key -> scope.launch { send(key) } }
    val commands = remote.commands
    Box(modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.TopCenter) {
        val width = if (isSideways()) Size.twoPanes else KeySize.remoteMax
        Box(Modifier.widthIn(max = width).padding(horizontal = Space.xl, vertical = Space.l)) {
            if (commands != null) {
                ModelRemoteLayout(commands.keys.keys, onKey)
            } else {
                when (remote.device.id) {
                    DeviceIds.TV, DeviceIds.SET_TOP_BOX, DeviceIds.DVD, DeviceIds.CABLE_BOX, DeviceIds.STREAMING_BOX ->
                        TvLayout(onKey)

                    DeviceIds.FAN -> FanLayout(send)

                    DeviceIds.AUDIO -> AudioLayout(send)

                    DeviceIds.PROJECTOR -> ProjectorLayout(onKey)

                    DeviceIds.CAMERA -> CameraLayout(onKey)

                    else -> GenericLayout(onKey)
                }
            }
        }
    }
}
