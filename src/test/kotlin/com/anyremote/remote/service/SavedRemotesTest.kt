package com.anyremote.remote.service

import android.content.Context
import android.net.Uri
import androidx.core.content.edit
import com.anyremote.remote.data.Backup
import com.anyremote.remote.data.BackupResult
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.SavedRemote
import com.anyremote.remote.data.writeBackup
import com.anyremote.remote.ir.AcState
import java.io.ByteArrayOutputStream
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SavedRemotesTest {
    private val context = RuntimeEnvironment.getApplication()
    private val tv = RemoteId(1, 101113)
    private val ac = RemoteId(3, 661)

    /** What version 0.0.8 left on the phone. */
    private fun oldPhone() {
        context.getSharedPreferences("mi_favorites_prefs", Context.MODE_PRIVATE).edit(commit = true) {
            putStringSet("favorites_list", setOf("1_101113", "3_661"))
            putString("name_1_101113", "Living room")
            putInt("codeset_1_101113", 2)
            putString("theme_mode", "dark")
            putBoolean("dynamic_color", true)
            putBoolean("vibration_enabled", false)
            putBoolean("ir_notice_dismissed", true)
        }
        AppSettings.init(context)
        SavedRemotes.init(context)
    }

    @Test fun `an update keeps the remotes, names, codes and settings of 0_0_8`() {
        oldPhone()
        assertEquals(
            listOf(SavedRemote(tv, "Living room", codeset = 2), SavedRemote(ac)),
            SavedRemotes.remotes.value
        )
        assertEquals(
            Settings(Appearance.DARK, dynamicColor = true, vibration = false, irNoticeSeen = true),
            AppSettings.state.value
        )
    }

    @Test fun `a removed remote comes back with its name and code`() {
        oldPhone()
        SavedRemotes.remove(context, tv)
        assertFalse(SavedRemotes.isSaved(context, tv))
        SavedRemotes.save(context, tv)
        assertEquals("Living room", SavedRemotes.remotes.value.first { it.id == tv }.name)
        assertEquals(2, SavedRemotes.codeset(context, tv))
    }

    @Test fun `the air conditioner keeps its last state after the app closed`() {
        val state = AcState(temp = 18, mode = "MH")
        SavedRemotes.setAcState(context, ac, state)
        assertEquals(state, SavedRemotes.acState(context, ac))
        assertNull(SavedRemotes.acState(context, tv))
    }

    @Test fun `the widget gets the remote used last, and another one when that is gone`() {
        oldPhone()
        SavedRemotes.setLastUsed(context, ac)
        assertEquals(ac, SavedRemotes.lastUsed(context)?.id)
        SavedRemotes.remove(context, ac)
        assertEquals(tv, SavedRemotes.lastUsed(context)?.id)
        SavedRemotes.remove(context, tv)
        assertNull(SavedRemotes.lastUsed(context))
    }

    @Test fun `add keeps what is here, and replace does not`() {
        oldPhone()
        val file = listOf(SavedRemote(tv, "Bedroom"), SavedRemote(RemoteId(6, 1), "Fan"))
        SavedRemotes.import(context, file, replace = false)
        assertEquals(listOf("Living room", null, "Fan"), SavedRemotes.remotes.value.map { it.name })
        SavedRemotes.import(context, file, replace = true)
        assertEquals(file, SavedRemotes.remotes.value)
    }

    @Test fun `a backup brings back remotes and settings on another phone`() = runTest {
        oldPhone()
        val catalog = requireNotNull(RemoteDatabase.load(context, Dispatchers.Unconfined))
        val uri = Uri.parse("content://files/backup.json")
        val out = ByteArrayOutputStream()
        shadowOf(context.contentResolver).registerOutputStream(uri, out)
        val before = SavedRemotes.remotes.value
        BackupFile.write(context, uri, BackupFile.make(context, Instant.EPOCH), Dispatchers.Unconfined)

        AppSettings.change(context) { Settings() }
        SavedRemotes.import(context, emptyList(), replace = true)
        shadowOf(context.contentResolver).registerInputStream(uri, out.toByteArray().inputStream())
        val read = BackupFile.read(context, uri, catalog, Dispatchers.Unconfined) as BackupResult.Ready
        BackupFile.bringBack(context, read.backup, replace = true)
        assertEquals(before, SavedRemotes.remotes.value)
        assertEquals(Appearance.DARK, AppSettings.state.value.appearance)
        assertFalse(AppSettings.state.value.vibration)
    }

    @Test fun `a broken file changes nothing, and unknown remotes are left out`() = runTest {
        oldPhone()
        val before = SavedRemotes.remotes.value
        val uri = Uri.parse("content://files/backup.json")
        val files = shadowOf(context.contentResolver)
        files.registerInputStream(uri, "{\"app\":".byteInputStream())
        assertEquals(BackupResult.Broken, BackupFile.read(context, uri, Catalog(emptyList()), Dispatchers.Unconfined))

        val unknown = Backup(Instant.EPOCH, listOf(SavedRemote(RemoteId(99, 99))))
        files.registerInputStream(uri, writeBackup(unknown).byteInputStream())
        val read = BackupFile.read(context, uri, Catalog(emptyList()), Dispatchers.Unconfined) as BackupResult.Ready
        assertTrue(read.backup.remotes.isEmpty())
        assertEquals(before, SavedRemotes.remotes.value)
    }
}
