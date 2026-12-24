package com.anyremote.remote.crash

import kotlin.coroutines.cancellation.CancellationException

/** What the app was doing, for the crash report. Only names from the code, never the person's data. */
internal object CrashTrail {
    @Volatile
    var screen = "start" // why: read by the crash handler, on whichever thread crashed

    @Volatile
    var action = "none" // why: the same

    /** Set by the app's start. Tests and the crash process leave it empty. */
    @Volatile
    var recorder: ((Throwable) -> Unit)? = null // why: needs a Context, which exists only after the start
}

/**
 * Goes around every whole action, such as open, save and import. An error nobody thought of is
 * recorded for the report, and [onError] tells the person. The app stays open. Null means it failed.
 */
inline fun <T> guard(action: String, onError: () -> Unit, block: () -> T): T? {
    noteAction(action)
    return try {
        block()
    } catch (e: CancellationException) {
        throw e // not an error: the person left the screen
    } catch (e: Throwable) { // Throwable, so OutOfMemoryError is here too
        recordError(e)
        onError()
        null
    }
}

@PublishedApi
internal fun noteAction(action: String) {
    CrashTrail.action = action
}

@PublishedApi
internal fun recordError(error: Throwable) {
    // why no guard: recording an error must never become the next error
    runCatching { CrashTrail.recorder?.invoke(error) }
}
