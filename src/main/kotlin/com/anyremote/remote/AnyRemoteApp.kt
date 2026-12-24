package com.anyremote.remote

import android.app.Application
import android.os.Build
import com.anyremote.remote.crash.CrashHandler
import com.anyremote.remote.crash.CrashReport
import com.anyremote.remote.crash.CrashTrail
import com.anyremote.remote.crash.guard
import com.anyremote.remote.service.AppLocale
import com.anyremote.remote.service.AppSettings
import com.anyremote.remote.service.SavedRemotes
import java.io.File

class AnyRemoteApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // The crash screen's own process must not report its own crashes, or it could loop.
        if (processName().endsWith(":crash")) return
        CrashHandler.install(this)
        CrashTrail.recorder = { CrashReport.saveSeen(this, CrashReport.format(it)) }
        guard("start", onError = {}) {
            AppSettings.init(this)
            SavedRemotes.init(this)
            AppLocale.moveOldChoice(this)
        }
    }

    private fun processName(): String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        getProcessName()
    } else {
        runCatching { File("/proc/self/cmdline").readText().trimEnd('\u0000') }.getOrDefault("")
    }
}
