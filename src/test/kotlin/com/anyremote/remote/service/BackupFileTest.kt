package com.anyremote.remote.service

import android.content.Context
import android.net.Uri
import androidx.core.content.edit
import com.anyremote.remote.data.Backup
import com.anyremote.remote.data.MAX_BACKUP_CHARS
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.SavedRemote
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class BackupFileTest {
    private val context = RuntimeEnvironment.getApplication()
    private val tv = RemoteId(1, 101113)

    private fun oldPhone() {
        context.getSharedPreferences("mi_favorites_prefs", Context.MODE_PRIVATE).edit(commit = true) {
            putStringSet("favorites_list", setOf("1_101113", "3_661"))
            putString("name_1_101113", "Living room")
            putInt("codeset_1_101113", 2)
            putString("theme_mode", "dark")
        }
        AppSettings.init(context)
        SavedRemotes.init(context)
    }

    @Test fun `a waiting import lives in a file and over the cap it is refused`() = runTest {
        oldPhone()
        val waiting =
            Backup(Instant.EPOCH, listOf(SavedRemote(tv, "Living room", codeset = 2)), mapOf("theme" to "dark"))
        assertTrue(BackupFile.stashPending(context, waiting, Dispatchers.Unconfined))
        assertEquals(waiting, BackupFile.pending(context))
        BackupFile.clearPending(context)
        assertNull(BackupFile.pending(context))

        val huge = waiting.copy(settings = mapOf("theme" to "x".repeat(MAX_BACKUP_CHARS)))
        assertFalse(BackupFile.stashPending(context, huge, Dispatchers.Unconfined))
        assertNull(BackupFile.pending(context))
    }

    @Test fun `a restore is checked whole before anything changes`() {
        oldPhone()
        val before = SavedRemotes.remotes.value
        assertThrows(IllegalArgumentException::class.java) {
            val bad = Backup(Instant.EPOCH, listOf(SavedRemote(tv, codeset = 9999)))
            BackupFile.bringBack(context, bad, replace = true)
        }
        assertEquals(before, SavedRemotes.remotes.value)
        assertThrows(IllegalArgumentException::class.java) {
            BackupFile.bringBack(
                context,
                Backup(Instant.EPOCH, listOf(SavedRemote(RemoteId(6, 1))), mapOf("theme" to "blue")),
                replace = true
            )
        }
        assertEquals(before, SavedRemotes.remotes.value)
        assertEquals(Appearance.DARK, AppSettings.state.value.appearance)
    }

    @Test fun `an oversized export never touches the chosen file`() = runTest {
        val uri = Uri.parse("content://files/backup.json")
        val out = ByteArrayOutputStream()
        shadowOf(context.contentResolver).registerOutputStream(uri, out)
        val huge = Backup(Instant.EPOCH, emptyList(), mapOf("theme" to "x".repeat(MAX_BACKUP_CHARS)))
        val failed =
            try {
                BackupFile.write(context, uri, huge, Dispatchers.Unconfined)
                false
            } catch (_: IOException) {
                true
            }
        assertTrue(failed)
        assertEquals(0, out.size())
    }
}
