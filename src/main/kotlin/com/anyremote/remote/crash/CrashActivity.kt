package com.anyremote.remote.crash

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.SnackbarHostState
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.anyremote.remote.MainActivity
import com.anyremote.remote.R
import com.anyremote.remote.service.AppLocale
import com.anyremote.remote.service.AppSettings
import com.anyremote.remote.service.Settings
import com.anyremote.remote.ui.theme.AnyRemoteTheme
import com.anyremote.remote.ui.theme.edgeToEdge
import kotlinx.coroutines.launch

/** Shows the report, and lets the person open the app again, copy it, or report it on GitHub. */
class CrashActivity : ComponentActivity() {
    private val snackbar = SnackbarHostState()

    override fun attachBaseContext(newBase: Context) {
        // If the saved language is what broke, this screen still opens in the phone's language.
        super.attachBaseContext(runCatching { AppLocale.wrap(newBase) }.getOrDefault(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val report = CrashReport.latest(this)
        if (report == null) {
            finish()
            return
        }
        val crashed = intent.getBooleanExtra(EXTRA_CRASHED, true)
        val dark = isDark()
        edgeToEdge(dark)
        setContent {
            // The app's own colors, because the phone's colors could be what failed.
            AnyRemoteTheme(darkTheme = dark) {
                CrashScreen(
                    report = report,
                    crashed = crashed,
                    snackbar = snackbar,
                    onOpenAgain = { if (crashed) openAgain() else finish() },
                    onCopy = { copy(report) },
                    onReport = { report(report) }
                )
            }
        }
    }

    /** This process starts fresh after a crash, so the setting is read here. */
    private fun isDark(): Boolean {
        val phoneIsDark =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val settings = runCatching { AppSettings.read(AppSettings.prefs(this)) }.getOrDefault(Settings())
        return settings.appearance.isDark(phoneIsDark)
    }

    override fun onDestroy() {
        // Leaving in any way, also with Back, means that the person saw the report.
        if (isFinishing) CrashReport.markSeen(this)
        super.onDestroy()
    }

    private fun copy(report: String) {
        putInClipboard(report)
        // Android 13 and newer show their own message when something is copied.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) say(R.string.crash_copied)
    }

    private fun putInClipboard(report: String) = getSystemService(ClipboardManager::class.java)
        ?.setPrimaryClip(ClipData.newPlainText(getString(R.string.crash_report), report))

    private fun report(report: String) {
        val url = CrashReport.issueUrl(report).toUri()
        if (Browsers.open(this, url, getString(R.string.crash_report_github))) return
        putInClipboard(report)
        say(R.string.crash_no_browser)
    }

    private fun say(message: Int) {
        lifecycleScope.launch { snackbar.showSnackbar(getString(message)) }
    }

    private fun openAgain() {
        CrashReport.markSeen(this)
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    companion object {
        private const val EXTRA_CRASHED = "crashed"

        fun intent(context: Context, crashed: Boolean = true) = Intent(context, CrashActivity::class.java)
            .putExtra(EXTRA_CRASHED, crashed)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
