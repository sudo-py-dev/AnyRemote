package com.anyremote.remote.crash

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.AppOutlinedButton
import com.anyremote.remote.ui.components.AppTextButton
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

/** Shows the whole report before anything is sent. [crashed] is false when opened from About. */
@Composable
internal fun CrashScreen(
    report: String,
    crashed: Boolean,
    snackbar: SnackbarHostState,
    onOpenAgain: () -> Unit,
    onCopy: () -> Unit,
    onReport: () -> Unit
) = Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { edges ->
    Column(
        Modifier.fillMaxSize().padding(edges).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.widthIn(max = Size.contentMax).fillMaxWidth().padding(Space.xl),
            verticalArrangement = Arrangement.spacedBy(Space.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painterResource(R.drawable.ic_bug_report),
                contentDescription = null,
                Modifier.size(Size.iconHero),
                MaterialTheme.colorScheme.error
            )
            Text(
                stringResource(if (crashed) R.string.crash_title else R.string.crash_report),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(R.string.crash_message),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            AppButton(
                stringResource(if (crashed) R.string.crash_open_again else R.string.back),
                onOpenAgain,
                Modifier.fillMaxWidth()
            )
            AppOutlinedButton(
                stringResource(R.string.crash_report_github),
                onReport,
                Modifier.fillMaxWidth(),
                R.drawable.ic_open_in_new
            )
            AppTextButton(stringResource(R.string.crash_copy), onCopy, Modifier.fillMaxWidth())
            ReportText(report)
        }
    }
}

/** Code reads from left to right, also when the app is in Hebrew or Arabic. */
@Composable
private fun ReportText(report: String) = CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Surface(
        Modifier.fillMaxWidth(),
        MaterialTheme.shapes.large,
        MaterialTheme.colorScheme.surfaceContainer
    ) {
        SelectionContainer {
            Text(
                report,
                Modifier.horizontalScroll(rememberScrollState()).padding(Space.l),
                fontFamily = FontFamily.Monospace,
                softWrap = false,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
