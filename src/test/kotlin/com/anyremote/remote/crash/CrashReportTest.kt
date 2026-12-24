package com.anyremote.remote.crash

import java.net.URLDecoder
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CrashReportTest {
    private val context = RuntimeEnvironment.getApplication()

    @After fun clean() {
        CrashTrail.screen = "start"
        CrashTrail.action = "none"
    }

    private fun report(error: Throwable) =
        CrashReport.format("0.0.9 (9), github", "16 (API 36)", "Google Pixel 9", error)

    @Test fun `a report says where it happened and what the app was doing`() {
        CrashTrail.screen = "remote"
        CrashTrail.action = "send signal"
        val lines = report(IllegalStateException("boom", NullPointerException())).lines()
        assertEquals(
            listOf(
                "App: 0.0.9 (9), github",
                "Android: 16 (API 36)",
                "Phone: Google Pixel 9",
                "Screen: remote",
                "Action: send signal",
                "Error: java.lang.IllegalStateException, caused by java.lang.NullPointerException"
            ),
            lines.take(6)
        )
        assertTrue(lines[6].startsWith("Code: CrashReportTest."))
    }

    @Test fun `the message of an error is never in the report`() {
        val text = report(IllegalStateException("Living room TV", RuntimeException("jane@example.com")))
        assertFalse(text.contains("Living room"))
        assertFalse(text.contains("jane"))
    }

    @Test fun `errors that point at each other end`() {
        val first = IllegalStateException()
        val second = IllegalArgumentException(first)
        first.initCause(second)
        assertEquals(1, Regex("caused by").findAll(report(first)).count())
    }

    @Test fun `a very deep error stays short`() {
        val error = StackOverflowError()
        error.stackTrace = Array(5000) { StackTraceElement("com.anyremote.Deep", "call$it", "Deep.kt", it) }
        assertEquals(6 + CrashReport.MAX_CODE_LINES, report(error).lines().size)
    }

    @Test fun `the link fills in the form with the whole report`() {
        val text = report(IllegalStateException())
        val url = CrashReport.issueUrl(text)
        assertTrue(url.startsWith("https://github.com/sudo-py-dev/AnyRemote/issues/new?template=crash_report.yml"))
        assertEquals(text, URLDecoder.decode(url.substringAfter("&report="), "UTF-8"))
        assertTrue(url.contains("title=Crash%3A+IllegalStateException"))
    }

    @Test fun `a new crash is shown once and stays in About`() {
        CrashReport.saveNew(context, "App: x")
        assertEquals("App: x", CrashReport.new(context))
        CrashReport.markSeen(context)
        assertNull(CrashReport.new(context))
        assertEquals("App: x", CrashReport.latest(context))
    }

    @Test fun `an error nobody thought of is recorded and does not close the app`() {
        val before = CrashTrail.recorder
        val recorded = mutableListOf<Throwable>()
        val told = mutableListOf<String>()
        try {
            CrashTrail.recorder = { recorded += it }
            assertNull(guard("save", onError = { told += "failed" }) { throw OutOfMemoryError() })
        } finally {
            CrashTrail.recorder = before
        }
        assertTrue(recorded.single() is OutOfMemoryError)
        assertEquals(listOf("failed"), told)
        assertEquals("save", CrashTrail.action)
    }
}
