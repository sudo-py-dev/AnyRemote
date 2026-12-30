package com.anyremote.remote.update

import android.content.Context
import androidx.core.content.edit
import com.anyremote.remote.BuildConfig
import com.anyremote.remote.crash.guard
import com.anyremote.remote.service.AppSettings
import java.io.IOException
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface UpdateState {
    data object Idle : UpdateState

    data object Checking : UpdateState

    data object Newest : UpdateState

    data class Available(val release: Release, val hidden: Boolean = false) : UpdateState

    data object Failed : UpdateState
}

/** Looks for a new version. Only the github flavor does, because a store updates its own apps. */
internal object Updates {
    val enabled: Boolean = BuildConfig.IN_APP_UPDATES
    private const val KEY_LAST_CHECK = "last_update_check"
    private const val KEY_LATER = "update_later_version"
    private val interval = Duration.ofDays(1)

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state = _state.asStateFlow()

    /** When the app opens: at most once a day, and quiet when it fails. */
    suspend fun checkQuietly(context: Context, now: Instant = Instant.now()) {
        val prefs = AppSettings.prefs(context)
        val last = Instant.ofEpochMilli(prefs.getLong(KEY_LAST_CHECK, 0))
        if (!enabled || !AppSettings.state.value.checkUpdates || !isDue(last, now)) return
        check(context, now)
        if (_state.value is UpdateState.Failed) _state.value = UpdateState.Idle
    }

    /** From Settings: always asks, and always answers. */
    suspend fun check(
        context: Context,
        now: Instant = Instant.now(),
        ask: suspend () -> Release? = { GitHubUpdates.newerThan(BuildConfig.VERSION_NAME) }
    ) {
        if (_state.value == UpdateState.Checking) return
        _state.value = UpdateState.Checking
        val prefs = AppSettings.prefs(context)
        try {
            guard("check for updates", onError = { _state.value = UpdateState.Failed }) {
                _state.value =
                    try {
                        // The attempt counts, not only a success: a phone without internet must
                        // not ask again on every start.
                        prefs.edit { putLong(KEY_LAST_CHECK, now.toEpochMilli()) }
                        val release = ask()
                        if (release == null) {
                            UpdateState.Newest
                        } else {
                            UpdateState.Available(release, prefs.getString(KEY_LATER, null) == release.version)
                        }
                    } catch (_: IOException) {
                        UpdateState.Failed
                    }
            }
        } finally {
            // why: a cancelled check leaves no answer, and Checking would wedge every later one
            if (_state.value == UpdateState.Checking) _state.value = UpdateState.Idle
        }
    }

    /** Hides the card until the version after this one. */
    fun later(context: Context, release: Release) {
        AppSettings.prefs(context).edit { putString(KEY_LATER, release.version) }
        _state.value = UpdateState.Available(release, hidden = true)
    }

    /** A clock that was set back must not stop the checks, so a time in the future is due too. */
    internal fun isDue(last: Instant, now: Instant) = last > now || Duration.between(last, now) >= interval
}
