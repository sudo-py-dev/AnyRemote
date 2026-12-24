package com.anyremote.remote.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import org.junit.Assert.assertEquals

/** A screen reader can only read a button that has a name. */
fun ComposeTestRule.checkNames(name: String) {
    val nameless =
        onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { node ->
            val words =
                node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                    node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
            words.all { it.isBlank() } && SemanticsProperties.EditableText !in node.config
        }
    assertEquals("$name: buttons with no name", emptyList<Any>(), nameless.map { it.config })
}
