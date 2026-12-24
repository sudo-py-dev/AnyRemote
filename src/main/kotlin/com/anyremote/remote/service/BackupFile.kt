package com.anyremote.remote.service

import android.content.Context
import android.net.Uri
import com.anyremote.remote.data.Backup
import com.anyremote.remote.data.BackupResult
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.MAX_BACKUP_CHARS
import com.anyremote.remote.data.readBackup
import com.anyremote.remote.data.readTextUpTo
import com.anyremote.remote.data.writeBackup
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

    /** Throws an IOException when the file cannot be written, for example on a full phone. */
    suspend fun write(context: Context, uri: Uri, backup: Backup, io: CoroutineDispatcher = Dispatchers.IO) =
        withContext(io) {
            val out = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("No file")
            out.use { it.write(writeBackup(backup).toByteArray()) }
        }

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

    /** Add keeps what is here now. Replace also brings the settings of the file. */
    fun bringBack(context: Context, backup: Backup, replace: Boolean) {
        SavedRemotes.import(context, backup.remotes, replace)
        if (!replace) return
        val saved = backup.settings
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
}
