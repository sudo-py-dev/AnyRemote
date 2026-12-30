package com.anyremote.remote.update

import com.anyremote.remote.service.AppSettings
import java.io.IOException
import java.time.Duration
import java.time.Instant
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GitHubUpdatesTest {
    private val context = RuntimeEnvironment.getApplication()
    private val now = Instant.parse("2026-12-24T10:00:00Z")

    private fun answer(tag: String = "v0.0.10", more: String = "", asset: String = "AnyRemote-0.0.10.apk") =
        """{"tag_name": "$tag", $more "body": "Hello\n- Faster start\n- More", "assets": [{"name": "$asset"}]}"""

    @Test fun `versions are compared as numbers`() {
        assertTrue(GitHubUpdates.isNewer("0.0.10", "0.0.2"))
        assertTrue(GitHubUpdates.isNewer("1.0.0", "0.99.99"))
        assertFalse(GitHubUpdates.isNewer("0.0.2", "0.0.10"))
        assertFalse(GitHubUpdates.isNewer("0.0.2", "0.0.2"))
    }

    @Test fun `a strange version is not an update`() = listOf(
        "0.0.3-rc.1",
        "../0.0.3",
        "0.0.300000000000",
        ""
    ).forEach {
        assertFalse(it, GitHubUpdates.isNewer(it, "0.0.2"))
    }

    @Test fun `a new release has its version, link and first point`() {
        val release = requireNotNull(GitHubUpdates.readRelease(answer(), "0.0.9"))
        assertEquals(Release("0.0.10", "Faster start"), release)
        assertEquals(
            "https://github.com/sudo-py-dev/AnyRemote/releases/download/v0.0.10/AnyRemote-0.0.10.apk",
            release.link
        )
    }

    @Test fun `a draft, a test release or one without the app is not an update`() {
        assertNull(GitHubUpdates.readRelease(answer(more = "\"draft\": true,"), "0.0.9"))
        assertNull(GitHubUpdates.readRelease(answer(more = "\"prerelease\": true,"), "0.0.9"))
        assertNull(GitHubUpdates.readRelease(answer(asset = "other.apk"), "0.0.9"))
        assertNull(GitHubUpdates.readRelease(answer(), "0.0.10"))
        assertThrows(JSONException::class.java) { GitHubUpdates.readRelease("<html>", "0.0.9") }
    }

    @Test fun `it checks once a day, also after the clock was set back`() {
        assertFalse(Updates.isDue(now - Duration.ofHours(23), now))
        assertTrue(Updates.isDue(now - Duration.ofDays(1), now))
        assertTrue(Updates.isDue(now + Duration.ofDays(9), now))
    }

    @Test fun `no internet is said, and later hides only this version`() = runTest {
        Updates.check(context, now) { throw IOException() }
        assertEquals(UpdateState.Failed, Updates.state.value)
        val release = Release("0.0.10", "")
        Updates.check(context, now) { release }
        assertEquals(UpdateState.Available(release), Updates.state.value)
        Updates.later(context, release)
        Updates.check(context, now) { release }
        assertEquals(UpdateState.Available(release, hidden = true), Updates.state.value)
        Updates.check(context, now) { Release("0.0.11", "") }
        assertEquals(UpdateState.Available(Release("0.0.11", "")), Updates.state.value)
    }

    @Test fun `a failed check still counts as the day's attempt`() = runTest {
        Updates.check(context, now) { throw IOException() }
        assertEquals(UpdateState.Failed, Updates.state.value)
        assertEquals(now.toEpochMilli(), AppSettings.prefs(context).getLong("last_update_check", 0))
    }

    @Test fun `a cancelled check does not wedge the next one`() = runTest {
        launch { Updates.check(context, now) { throw CancellationException() } }.join()
        assertEquals(UpdateState.Idle, Updates.state.value)
        Updates.check(context, now) { null }
        assertEquals(UpdateState.Newest, Updates.state.value)
    }

    @Test fun `nothing is asked when automatic checks are off`() = runTest {
        Updates.check(context, now) { null }
        AppSettings.change(context) { it.copy(checkUpdates = false) }
        Updates.checkQuietly(context, now + Duration.ofDays(30))
        AppSettings.change(context) { it.copy(checkUpdates = true) }
        assertEquals(UpdateState.Newest, Updates.state.value)
    }
}
