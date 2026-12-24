package com.anyremote.remote.crash

import android.content.Context
import android.os.Build
import com.anyremote.remote.BuildConfig
import java.io.File
import java.net.URLEncoder

/**
 * Builds and stores the report for an error. It has only what is needed to find the problem, and
 * never the error's message, because a message can hold a name, a link or a file path.
 */
internal object CrashReport {
    private const val NEW_FILE = "last-crash.txt"
    private const val SEEN_FILE = "last-report.txt"

    // .github/ISSUE_TEMPLATE/crash_report.yml; "report" is the id of its report field.
    private const val ISSUES_URL =
        "https://github.com/sudo-py-dev/AnyRemote/issues/new?template=crash_report.yml"

    private const val MAX_CAUSES = 5
    internal const val MAX_CODE_LINES = 8
    private const val MAX_FIELD_CHARS = 200
    private const val MAX_REPORT_CHARS = 4096

    fun format(error: Throwable): String = format(
        app = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}), ${BuildConfig.FLAVOR}",
        android = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        phone = "${Build.MANUFACTURER} ${Build.MODEL}",
        error = error
    )

    internal fun format(app: String, android: String, phone: String, error: Throwable): String {
        // A cause can point back at its own error, so each one is counted once.
        val causes =
            generateSequence(error) { it.cause }.take(MAX_CAUSES).distinctBy { System.identityHashCode(it) }.toList()
        val code =
            causes.last().stackTrace.take(MAX_CODE_LINES).map {
                "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}"
            }
        return listOf(
            "App: $app",
            "Android: $android",
            "Phone: $phone",
            "Screen: ${CrashTrail.screen}",
            "Action: ${CrashTrail.action}",
            "Error: ${causes.joinToString(", caused by ") { it.javaClass.name }}",
            "Code: ${code.joinToString("\n      ")}"
        )
            .joinToString("\n") { line -> line.take(MAX_FIELD_CHARS * MAX_CODE_LINES) }
            .take(MAX_REPORT_CHARS)
    }

    /** The issue form with the report filled in. */
    fun issueUrl(report: String): String {
        val error = report.lineSequence().firstOrNull { it.startsWith("Error: ") }.orEmpty()
        val title = "Crash: ${error.substringAfterLast(' ').substringAfterLast('.')}"
        return "$ISSUES_URL&title=${encode(title)}&report=${encode(report)}"
    }

    private fun encode(text: String) = URLEncoder.encode(text, Charsets.UTF_8.name())

    /** A crash the person has not seen yet. It is shown the next time the app opens. */
    fun saveNew(context: Context, report: String) = file(context, NEW_FILE).writeText(report)

    /** An error the app survived. It only waits in About, in case the person wants to send it. */
    fun saveSeen(context: Context, report: String) = file(context, SEEN_FILE).writeText(report)

    fun new(context: Context): String? = read(file(context, NEW_FILE))

    /** The newest report of either kind, for the row in About. */
    fun latest(context: Context): String? = new(context) ?: read(file(context, SEEN_FILE))

    fun markSeen(context: Context) {
        val new = file(context, NEW_FILE)
        if (new.exists()) new.renameTo(file(context, SEEN_FILE))
    }

    // Kept out of backups: a report is only about the phone it happened on.
    private fun file(context: Context, name: String) = File(context.noBackupFilesDir, name)

    private fun read(file: File): String? =
        runCatching { file.takeIf { it.isFile && it.length() <= MAX_REPORT_CHARS * 4 }?.readText() }
            .getOrNull()
            ?.take(MAX_REPORT_CHARS)
            ?.takeIf { it.isNotBlank() }
}
