package com.anyremote.remote.service

import android.content.Context
import android.net.Uri
import com.anyremote.remote.data.Backup
import com.anyremote.remote.data.BackupResult
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.MAX_BACKUP_CHARS
import com.anyremote.remote.data.readBackup
import com.anyremote.remote.data.readTextUpTo
import com.anyremote.remote.data.requireValid
import com.anyremote.remote.data.writeBackup
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Saves all remotes and settings in one file the person chooses, and brings them back. */
object BackupFile {
    const val MIME = "application/json"
    private const val THEME = "theme"
    private const val DYNAMIC_COLOR = "dynamicColor"
    private const val VIBRATION = "vibration"
    private const val CHECK_UPDATES = "checkUpdates"
    private const val LANGUAGE = "language"
    private const val PENDING = "pending-import.json"

    fun make(context: Context, now: Instant): Backup {
        val settings = AppSettings.state.value
        return Backup(
            now,
            SavedRemotes.remotes.value,
            listOfNotNull(
                THEME to settings.appearance.key,
                DYNAMIC_COLOR to settings.dynamicColor.toString(),
                VIBRATION to settings.vibration.toString(),
                CHECK_UPDATES to settings.checkUpdates.toString(),
                AppLocale.chosen(context)?.let { LANGUAGE to it }
            ).toMap()
        )
    }

    /**
     * Throws an IOException when the file cannot be written, for example on a full phone.
     * The backup is written whole to a temp file first, and only then copied over the
     * chosen file, so a failure before that leaves an older backup there untouched.
     */
    suspend fun write(context: Context, uri: Uri, backup: Backup, io: CoroutineDispatcher = Dispatchers.IO) =
        withContext(io) {
            val text = writeBackup(backup)
            if (text.length > MAX_BACKUP_CHARS) throw IOException("Too big")
            val staged = File.createTempFile("anyremote-export", ".json", context.cacheDir)
            try {
                FileOutputStream(staged).use { out ->
                    out.write(text.toByteArray())
                    out.fd.sync()
                }
                val out = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("No file")
                out.use { target -> staged.inputStream().use { it.copyTo(target) } }
            } finally {
                staged.delete()
            }
        }

    /**
     * A backup waiting for the person's answer lives in this file, never in saved
     * state: at up to a megabyte it would break rotation (TransactionTooLarge).
     * False when it is over the cap or cannot be written.
     */
    suspend fun stashPending(context: Context, backup: Backup, io: CoroutineDispatcher = Dispatchers.IO): Boolean =
        withContext(io) {
            val text = writeBackup(backup)
            if (text.length > MAX_BACKUP_CHARS) return@withContext false
            try {
                val staged = File(context.noBackupFilesDir, "$PENDING.tmp")
                FileOutputStream(staged).use { out ->
                    out.write(text.toByteArray())
                    out.fd.sync()
                }
                staged.renameTo(pendingFile(context))
            } catch (_: IOException) {
                false
            }
        }

    /** The waiting backup, or null when there is none or it is damaged. */
    fun pending(context: Context): Backup? = try {
        val file = pendingFile(context)
        if (!file.isFile) {
            null
        } else {
            (readBackup(file.inputStream().use { it.readTextUpTo(MAX_BACKUP_CHARS) }) as? BackupResult.Ready)?.backup
        }
    } catch (_: IOException) {
        null
    }

    fun clearPending(context: Context) {
        pendingFile(context).delete()
        File(context.noBackupFilesDir, "$PENDING.tmp").delete()
    }

    private fun pendingFile(context: Context) = File(context.noBackupFilesDir, PENDING)

    /** Only reads. Remotes this version does not know are left out. */
    suspend fun read(
        context: Context,
        uri: Uri,
        catalog: Catalog,
        io: CoroutineDispatcher = Dispatchers.IO
    ): BackupResult = withContext(io) {
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException("No file")
        val result = readBackup(input.use { it.readTextUpTo(MAX_BACKUP_CHARS) })
        if (result !is BackupResult.Ready) return@withContext result
        val known = result.backup.remotes.filter { catalog.find(it.id) != null }
        BackupResult.Ready(result.backup.copy(remotes = known))
    }

    /**
     * Add keeps what is here now. Replace also brings the settings of the file.
     * The whole backup, settings included, is checked before anything changes.
     */
    fun bringBack(context: Context, backup: Backup, replace: Boolean) {
        backup.requireValid()
        val saved = backup.settings
        if (replace) requireSettings(saved)
        SavedRemotes.import(context, backup.remotes, replace)
        if (!replace) return
        AppSettings.change(context) { now ->
            now.copy(
                appearance = saved[THEME]?.let(Appearance::of) ?: now.appearance,
                dynamicColor = saved[DYNAMIC_COLOR]?.toBooleanStrictOrNull() ?: now.dynamicColor,
                vibration = saved[VIBRATION]?.toBooleanStrictOrNull() ?: now.vibration,
                checkUpdates = saved[CHECK_UPDATES]?.toBooleanStrictOrNull() ?: now.checkUpdates
            )
        }
        val language = saved[LANGUAGE].takeIf { it in AppLocale.languages }
        if (language != AppLocale.chosen(context)) AppLocale.choose(context, language)
    }

    /** Known settings must hold a known value. Unknown ones are left for a newer version. */
    private fun requireSettings(saved: Map<String, String>) {
        require(saved[THEME]?.let { theme -> Appearance.entries.any { it.key == theme } } ?: true) { "Bad theme" }
        listOf(DYNAMIC_COLOR, VIBRATION, CHECK_UPDATES).forEach { key ->
            require(saved[key]?.toBooleanStrictOrNull() != null || saved[key] == null) { "Bad setting" }
        }
        require(saved[LANGUAGE]?.let { it in AppLocale.languages } ?: true) { "Bad language" }
    }
}
