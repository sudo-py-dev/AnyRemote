package com.anyremote.remote.ui.components

import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteRequestUrlTest {
    private fun params(url: String): Map<String, String> =
        url.substringAfter('?').split('&').associate {
            val (key, value) = it.split('=', limit = 2)
            key to URLDecoder.decode(value, Charsets.UTF_8.name())
        }

    @Test
    fun opensTheRemoteRequestFormWithTheBrandFilledIn() {
        val url = remoteRequestUrl("  Tadiran  ")

        assertTrue(url.startsWith("https://github.com/sudo-py-dev/AnyRemote/issues/new?"))
        val params = params(url)
        assertEquals("remote_request.yml", params["template"])
        assertEquals("Remote: Tadiran", params["title"])
        assertEquals("Tadiran", params["brand"])
    }

    @Test
    fun encodesTextThatWouldBreakTheQuery() {
        val params = params(remoteRequestUrl("A&B=C #1 תדיראן"))

        assertEquals("A&B=C #1 תדיראן", params["brand"])
        assertEquals(setOf("template", "title", "brand"), params.keys)
    }
}
