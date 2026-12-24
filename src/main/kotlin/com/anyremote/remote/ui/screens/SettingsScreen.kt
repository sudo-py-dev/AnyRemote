package com.anyremote.remote.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.BuildConfig
import com.anyremote.remote.R
import com.anyremote.remote.crash.Browsers
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.service.AppSettings
import com.anyremote.remote.ui.helpers.rememberHaptics
import com.anyremote.remote.update.UpdateState
import com.anyremote.remote.update.Updates
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(catalog: Catalog, onWhatsNew: () -> Unit, onAbout: () -> Unit, onBack: () -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val say: (String) -> Unit = {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(it)
        }
    }
    SettingsPage(stringResource(R.string.settings), onBack, snackbar) {
        AppearanceGroup()
        RemotesGroup(catalog, say)
        SupportGroup(say, onWhatsNew, onAbout)
    }
}

@Composable
private fun RemotesGroup(catalog: Catalog, say: (String) -> Unit) {
    val context = LocalContext.current
    val settings by AppSettings.state.collectAsStateWithLifecycle()
    val haptic = rememberHaptics()
    SettingsGroup(stringResource(R.string.your_remotes)) {
        SettingsSwitch(
            R.drawable.ic_mobile_vibrate,
            stringResource(R.string.vibration_toggle),
            settings.vibration,
            stringResource(R.string.vibration_subtitle)
        ) { on ->
            AppSettings.change(context) { it.copy(vibration = on) }
            if (on) haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
        }
        QuickSettingsRow(say)
        BackupRows(catalog, say)
    }
}

@Composable
private fun SupportGroup(say: (String) -> Unit, onWhatsNew: () -> Unit, onAbout: () -> Unit) {
    val context = LocalContext.current
    val linkFailed = stringResource(R.string.about_link_error)
    val feedback = stringResource(R.string.about_feedback)
    SettingsGroup(stringResource(R.string.support)) {
        if (Updates.enabled) UpdateRows()
        SettingsRow(R.drawable.ic_campaign, stringResource(R.string.whats_new), onClick = onWhatsNew)
        SettingsRow(R.drawable.ic_feedback, feedback, end = R.drawable.ic_open_in_new) {
            // A browser, because the GitHub app shows an empty issue without the forms.
            if (!Browsers.open(context, "$PROJECT_URL/issues/new/choose".toUri(), feedback)) say(linkFailed)
        }
        SettingsRow(
            R.drawable.ic_info,
            stringResource(R.string.about_title),
            stringResource(R.string.update_version, BuildConfig.VERSION_NAME),
            onClick = onAbout
        )
    }
}

@Composable
private fun UpdateRows() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by AppSettings.state.collectAsStateWithLifecycle()
    val state by Updates.state.collectAsStateWithLifecycle()
    val available = state as? UpdateState.Available
    SettingsSwitch(
        R.drawable.ic_autorenew,
        stringResource(R.string.update_automatic),
        settings.checkUpdates,
        stringResource(R.string.update_automatic_detail)
    ) { on -> AppSettings.change(context) { it.copy(checkUpdates = on) } }
    SettingsRow(
        R.drawable.ic_mobile_arrow_down,
        stringResource(if (available == null) R.string.update_check else R.string.update_download),
        updateText(state),
        if (available == null) R.drawable.ic_chevron_right else R.drawable.ic_open_in_new
    ) {
        if (available == null || !openLink(context, available.release.link)) scope.launch { Updates.check(context) }
    }
}

@Composable
private fun updateText(state: UpdateState): String = when (state) {
    UpdateState.Idle -> stringResource(R.string.update_version, BuildConfig.VERSION_NAME)
    UpdateState.Checking -> stringResource(R.string.update_checking)
    UpdateState.Newest -> stringResource(R.string.update_latest, BuildConfig.VERSION_NAME)
    UpdateState.Failed -> stringResource(R.string.update_check_failed)
    is UpdateState.Available -> stringResource(R.string.update_available, state.release.version)
}
