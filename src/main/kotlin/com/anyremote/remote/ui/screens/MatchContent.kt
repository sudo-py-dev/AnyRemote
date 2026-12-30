package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.anyremote.remote.R
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.service.RemoteSignals
import com.anyremote.remote.ui.components.BackTopBar
import com.anyremote.remote.ui.components.Badge
import com.anyremote.remote.ui.components.RemoteButton
import com.anyremote.remote.ui.helpers.defaultName
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
internal fun MatchContent(
    remote: CatalogRemote,
    state: MatchState,
    snackbar: SnackbarHostState,
    onTest: () -> Unit,
    onMove: (Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) = Scaffold(
    topBar = { BackTopBar(stringResource(R.string.pair_new_remote), onBack) },
    snackbarHost = { SnackbarHost(snackbar) }
) { edges ->
    BoxWithConstraints(Modifier.fillMaxSize().padding(edges), Alignment.TopCenter) {
        val page = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = Space.xl, vertical = Space.l)
        if (state.exhausted) {
            Column(page.widthIn(max = Size.contentMax)) { MatchNone(remote, snackbar, onRetry) }
            // A phone held sideways: side by side, so the button is there without scrolling.
        } else if (maxHeight < Size.lowWindow && maxWidth >= Size.lowWindow) {
            Row(page.fillMaxWidth(), Arrangement.spacedBy(Space.xxl), Alignment.CenterVertically) {
                What(remote, state, Modifier.weight(1f))
                Test(remote, state, onTest, onMove, Modifier.weight(1f))
            }
        } else {
            Column(page.widthIn(max = Size.contentMax), Arrangement.spacedBy(Space.xxl)) {
                What(remote, state)
                Test(remote, state, onTest, onMove)
            }
        }
    }
}

@Composable
private fun What(remote: CatalogRemote, state: MatchState, modifier: Modifier = Modifier) =
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m), Alignment.CenterHorizontally) {
        Badge(remote.device.icon, Size.badgeLarge)
        Text(
            remote.defaultName(LocalContext.current),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.point_blaster_instruction),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        // why: generic sets are not this brand's codes, and may never match. An air conditioner
        // has one generic set, so the note follows the brand, not the number of sets.
        if (showsGenericNote(remote)) {
            Text(
                stringResource(R.string.generic_codes_note),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
        if (state.codesets > 1) {
            Text(
                stringResource(R.string.info_banner_text),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }

@Composable
private fun Test(
    remote: CatalogRemote,
    state: MatchState,
    onTest: () -> Unit,
    onMove: (Int) -> Unit,
    modifier: Modifier = Modifier
) = Column(modifier.fillMaxWidth(), Arrangement.spacedBy(Space.xl), Alignment.CenterHorizontally) {
    val free = !state.sending && state.tested == null
    val (label, icon) = testLook(RemoteSignals.testKey(remote))
    RemoteButton(
        onTest,
        Modifier.sizeIn(minWidth = KeySize.shutter, minHeight = KeySize.shutter),
        enabled = free,
        container = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Column(Modifier.padding(Space.l), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(Size.iconHero))
            Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
        }
    }
    // Only when there is another signal to try.
    if (state.codesets > 1) CodesetPicker(state, free, onMove)
}

private fun testLook(key: RemoteKey): Pair<Int, Int> = when (key) {
    RemoteKey.HOME -> R.string.cd_home to R.drawable.ic_home
    RemoteKey.SPEED_UP -> R.string.button_fan_speed to R.drawable.ic_air
    RemoteKey.MUTE -> R.string.cd_mute to R.drawable.ic_volume_off
    RemoteKey.SHUTTER -> R.string.cd_shutter to R.drawable.ic_photo_camera
    else -> R.string.cd_power to R.drawable.ic_power_settings_new
}

@Composable
private fun CodesetPicker(state: MatchState, enabled: Boolean, onMove: (Int) -> Unit) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton({ onMove(-1) }, enabled = enabled) {
            Icon(painterResource(R.drawable.ic_keyboard_arrow_left), stringResource(R.string.cd_previous_code))
        }
        Text(
            stringResource(R.string.code_set_of, state.codeset, state.codesets),
            Modifier.weight(1f, fill = false).padding(horizontal = Space.s).semantics {
                liveRegion = LiveRegionMode.Polite
            },
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        IconButton({ onMove(1) }, enabled = enabled) {
            Icon(painterResource(R.drawable.ic_keyboard_arrow_right), stringResource(R.string.cd_next_code))
        }
    }
