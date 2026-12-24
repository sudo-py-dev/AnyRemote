package com.anyremote.remote

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.crash.CrashActivity
import com.anyremote.remote.crash.CrashReport
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.service.AppLocale
import com.anyremote.remote.service.AppSettings
import com.anyremote.remote.service.ShortcutHelper
import com.anyremote.remote.ui.theme.AnyRemoteTheme
import com.anyremote.remote.ui.theme.edgeToEdge
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    /** The remote of a shortcut or the widget, until it is open. */
    private val asked = MutableStateFlow<RemoteId?>(null)

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLocale.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Only on a fresh start. After rotation the person may already be somewhere else.
        if (savedInstanceState == null) {
            asked.value = ShortcutHelper.readIntent(intent)
            // A crash in the background, such as in the widget, could not show its report then.
            if (CrashReport.new(this) != null) startActivity(CrashActivity.intent(this))
        }

        setContent {
            val settings by AppSettings.state.collectAsStateWithLifecycle()
            val dark = settings.appearance.isDark(isSystemInDarkTheme())
            LaunchedEffect(dark) { edgeToEdge(dark) }
            AnyRemoteTheme(dark, settings.dynamicColor) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val open by asked.collectAsStateWithLifecycle()
                    CatalogGate { catalog ->
                        AppNavigation(catalog, open, onOpened = { asked.value = null })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        asked.value = ShortcutHelper.readIntent(intent)
    }
}
