package com.anyremote.remote.service

import androidx.core.content.pm.ShortcutManagerCompat
import com.anyremote.remote.data.RemoteId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ShortcutHelperTest {
    private val context = RuntimeEnvironment.getApplication()
    private val tv = RemoteId(1, 101113)

    private fun dynamicLabels() = ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_DYNAMIC)
        .map { it.shortLabel.toString() }

    @Test fun `renaming a remote renames its shortcut in the icon menu too`() {
        SavedRemotes.save(context, tv)
        ShortcutHelper.addNow(context, tv, "Living room")
        assertEquals(listOf("Living room"), dynamicLabels())
        ShortcutHelper.renameNow(context, tv, "Bedroom")
        assertEquals(listOf("Bedroom"), dynamicLabels())
    }

    @Test fun `removing a remote takes its shortcut out of the icon menu`() {
        SavedRemotes.save(context, tv)
        ShortcutHelper.addNow(context, tv, "Living room")
        SavedRemotes.remove(context, tv)
        ShortcutHelper.syncNow(context, tv)
        assertTrue(dynamicLabels().isEmpty())
    }

    @Test fun `a saved remote keeps its shortcut in the icon menu`() {
        SavedRemotes.save(context, tv)
        ShortcutHelper.addNow(context, tv, "Living room")
        ShortcutHelper.syncNow(context, tv)
        assertEquals(listOf("Living room"), dynamicLabels())
    }
}
