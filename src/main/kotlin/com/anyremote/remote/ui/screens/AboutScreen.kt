package com.anyremote.remote.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.anyremote.remote.BuildConfig
import com.anyremote.remote.R
import com.anyremote.remote.crash.CrashActivity
import com.anyremote.remote.crash.CrashReport
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val linkFailed = stringResource(R.string.about_link_error)
    AboutContent(
        hasReport = remember { CrashReport.latest(context) != null },
        snackbar = snackbar,
        onLink = { if (!openLink(context, it)) scope.launch { snackbar.showSnackbar(linkFailed) } },
        onReport = { context.startActivity(CrashActivity.intent(context, crashed = false)) },
        onBack = onBack
    )
}

@Composable
internal fun AboutContent(
    hasReport: Boolean,
    snackbar: SnackbarHostState,
    onLink: (String) -> Unit,
    onReport: () -> Unit,
    onBack: () -> Unit
) = SettingsPage(stringResource(R.string.about_title), onBack, snackbar) {
    AppCard()
    Spacer(Modifier.height(Space.xl))
    SettingsCard {
        val out = R.drawable.ic_open_in_new
        SettingsRow(R.drawable.ic_github, stringResource(R.string.about_source), end = out) { onLink(PROJECT_URL) }
        SettingsRow(R.drawable.ic_privacy_tip, stringResource(R.string.about_privacy), end = out) {
            onLink("$PROJECT_URL#privacy")
        }
        SettingsRow(R.drawable.ic_gavel, stringResource(R.string.about_license), "MIT", out) {
            onLink("$PROJECT_URL/blob/main/LICENSE")
        }
        SettingsRow(
            R.drawable.ic_bug_report,
            stringResource(R.string.crash_reports),
            stringResource(if (hasReport) R.string.crash_reports_one else R.string.crash_reports_none),
            enabled = hasReport,
            onClick = onReport
        )
    }
}

@Composable
private fun AppCard() = Column(
    Modifier.fillMaxWidth().padding(vertical = Space.l),
    Arrangement.spacedBy(Space.s),
    Alignment.CenterHorizontally
) {
    Box(
        Modifier
            .size(Size.badgeHero)
            .background(colorResource(R.color.launcher_background), MaterialTheme.shapes.large)
    ) {
        Image(painterResource(R.drawable.launcher_remote), contentDescription = null, Modifier.fillMaxSize())
    }
    Text(
        stringResource(R.string.app_name),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineSmall
    )
    Text(
        stringResource(R.string.update_version, BuildConfig.VERSION_NAME),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(stringResource(R.string.about_description), textAlign = TextAlign.Center)
}
