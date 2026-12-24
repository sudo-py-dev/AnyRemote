package com.anyremote.remote.ui.screens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListsTest {
    @Test fun `the changelog of the app can be read`() {
        val notes = readChangelog(File("CHANGELOG.md").readText())
        assertEquals("0.0.1", notes.last().version)
        assertTrue(notes.all { it.version.matches(Regex("\\d+\\.\\d+\\.\\d+")) && it.points.isNotEmpty() })
        assertEquals(notes.size, notes.map { it.version }.toSet().size)
    }

    @Test fun `a strange changelog is an empty list`() =
        listOf("", "Hello", "# Title only").forEach { assertTrue(it, readChangelog(it).isEmpty()) }
}
