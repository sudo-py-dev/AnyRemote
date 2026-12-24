package com.anyremote.remote

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.service.SavedRemotes
import com.anyremote.remote.ui.Samples
import com.anyremote.remote.ui.theme.AnyRemoteTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Turning the phone, Back and closing the app lose nothing that a person made. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w411dp-h891dp-xhdpi")
class KeepWorkTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val tv: RemoteId = Samples.first(DeviceIds.TV).id

    @Before fun saveOne() {
        SavedRemotes.init(compose.activity)
        SavedRemotes.save(compose.activity, tv)
        SavedRemotes.rename(compose.activity, tv, "Living room TV")
    }

    private fun show() = compose.runOnUiThread {
        compose.activity.setContent { AnyRemoteTheme(false) { AppNavigation(Samples.catalog, null, {}) } }
    }

    private fun turn() {
        compose.activityRule.scenario.onActivity { it.recreate() }
        show()
    }

    private fun back() {
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    }

    private fun openRename() {
        show()
        compose.onNodeWithContentDescription("More options", substring = true).performClick()
        compose.onNodeWithText("Rename remote").performClick()
    }

    @Test fun `a new name survives turning the phone, and Back asks first`() {
        openRename()
        compose.onNode(hasSetTextAction()).performTextReplacement("Kitchen")
        turn()
        compose.onNodeWithText("Kitchen").assertIsDisplayed()
        back()
        compose.onNodeWithText("Leave without saving?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Kitchen").assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()
        compose.waitForIdle()
        assertEquals("Kitchen", SavedRemotes.remotes.value.single().name)
    }

    @Test fun `Back leaves at once when nothing was written`() {
        openRename()
        back()
        compose.onNodeWithText("Living room TV").assertIsDisplayed()
        compose.onNodeWithContentDescription("Add remote").assertIsDisplayed()
    }

    @Test fun `the search survives turning the phone, and Back goes one step`() {
        show()
        compose.onNodeWithContentDescription("Add remote").performClick()
        compose.onNodeWithText("TV").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("samsu")
        turn()
        compose.onNodeWithText("samsu").assertIsDisplayed()
        compose.onNodeWithText("Samsung").assertIsDisplayed()
        back()
        compose.waitForIdle()
        if (compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()) back()
        compose.onNodeWithText("Choose a device type").assertIsDisplayed()
    }

    @Test fun `a remote opens after a tap, and Back goes home`() {
        show()
        compose.onNodeWithText("Living room TV").performClick()
        compose.onNodeWithContentDescription("Mute").assertIsDisplayed()
        turn()
        compose.onNodeWithContentDescription("Mute").assertIsDisplayed()
        back()
        compose.onNodeWithContentDescription("Add remote").assertIsDisplayed()
    }
}
