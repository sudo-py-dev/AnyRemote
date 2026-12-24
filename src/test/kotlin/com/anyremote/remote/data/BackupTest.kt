package com.anyremote.remote.data

import com.anyremote.remote.ir.AcState
import java.io.IOException
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupTest {
    private val backup =
        Backup(
            Instant.parse("2026-12-24T10:00:00Z"),
            listOf(
                SavedRemote(RemoteId(3, 4), "מזגן \"סלון\" 🏠", ac = AcState(temp = 19, mode = "MH")),
                SavedRemote(RemoteId(1, 7), codeset = 2)
            ),
            mapOf("theme" to "dark")
        )

    @Test fun `everything comes back from a backup`() =
        assertEquals(BackupResult.Ready(backup), readBackup(writeBackup(backup)))

    @Test fun `the same remote twice is one remote`() {
        val twice = writeBackup(backup.copy(remotes = backup.remotes + backup.remotes))
        assertEquals(BackupResult.Ready(backup), readBackup(twice))
    }

    @Test fun `a file from a newer version asks for an update`() = assertEquals(
        BackupResult.TooNew,
        readBackup(writeBackup(backup).replace("\"version\": 1", "\"version\": 2"))
    )

    @Test fun `a broken or strange file is not a backup`() {
        val good = writeBackup(backup)
        val bad =
            listOf(
                "",
                "hello",
                "[]",
                "{}",
                good.dropLast(20),
                good.replace("AnyRemote", "OtherApp"),
                good.replace("2026-12-24T", "yesterday"),
                good.replace("\"codeset\": 2", "\"codeset\": 9999"),
                good.replace("MH", "XX")
            )
        bad.forEach { assertEquals(it, BackupResult.Broken, readBackup(it)) }
    }

    @Test fun `a huge file is stopped before it fills the memory`() {
        val huge = ByteArray(5000).inputStream()
        assertThrows(IOException::class.java) { huge.readTextUpTo(4000) }
        assertEquals("שלום", "שלום".byteInputStream().readTextUpTo(8))
    }
}
