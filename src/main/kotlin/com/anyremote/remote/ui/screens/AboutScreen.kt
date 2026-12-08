package com.anyremote.remote.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.anyremote.remote.BuildConfig
import com.anyremote.remote.R
import com.anyremote.remote.crash.Browsers
import kotlinx.coroutines.launch

private const val PROJECT_URL = "https://github.com/sudo-py-dev/AnyRemote"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBackClick: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val linkError = stringResource(R.string.about_link_error)

    fun openLink(url: String) {
        try {
            uriHandler.openUri(url)
        } catch (_: IllegalArgumentException) {
            scope.launch { snackbar.showSnackbar(linkError) }
        }
    }

    // Issue forms open in a browser: the GitHub app shows a blank issue without the templates.
    val context = LocalContext.current
    val feedbackLabel = stringResource(R.string.about_feedback)
    fun openIssueForms() {
        if (!Browsers.open(context, "$PROJECT_URL/issues/new/choose".toUri(), feedbackLabel)) {
            scope.launch { snackbar.showSnackbar(linkError) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier =
                    Modifier.widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = MaterialTheme.shapes.large,
                        color = colorResource(R.color.launcher_background),
                    ) {
                        Image(
                            painterResource(R.drawable.launcher_remote),
                            contentDescription = null,
                        )
                    }
                    Column {
                        Text(
                            stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            stringResource(R.string.update_version, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.about_description),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(
                        when (BuildConfig.FLAVOR) {
                            "fdroid" -> R.string.update_fdroid
                            "play" -> R.string.update_play
                            else -> R.string.about_update_github
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )

                SettingsGroup(stringResource(R.string.about_project)) {
                    SettingsItem(
                        icon = Icons.Outlined.Code,
                        title = stringResource(R.string.about_source),
                        summary = "sudo-py-dev / GitHub",
                        onClick = { openLink(PROJECT_URL) },
                    )
                    SettingsItem(
                        icon = Icons.Outlined.Feedback,
                        title = feedbackLabel,
                        onClick = { openIssueForms() },
                    )
                    SettingsItem(
                        icon = Icons.Outlined.PrivacyTip,
                        title = stringResource(R.string.about_privacy),
                        onClick = { openLink("$PROJECT_URL#-privacy") },
                    )
                    SettingsItem(
                        icon = Icons.Outlined.Gavel,
                        title = stringResource(R.string.about_license),
                        summary = "MIT",
                        onClick = { openLink("$PROJECT_URL/blob/main/LICENSE") },
                    )
                }
            }
        }
    }
}
