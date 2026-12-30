package com.anyremote.remote.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.crash.guard
import com.anyremote.remote.data.Backup
import com.anyremote.remote.data.BackupResult
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.service.BackupFile
import com.anyremote.remote.ui.components.AppTextButton
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

/** Android's file picker opens and saves the file, so no permission is needed. */
@Composable
internal fun BackupRows(catalog: Catalog, say: (String) -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    // Only a yes/no is saved, so rotation keeps the question. The backup itself
    // waits in a file: as saved text it could be a megabyte and break rotation.
    val (waiting, setWaiting) = rememberSaveable { mutableStateOf(false) }
    val backup = remember(waiting) { if (waiting) BackupFile.pending(context) else null }
    LaunchedEffect(waiting, backup) { if (waiting && backup == null) setWaiting(false) }

    val export =
        rememberLauncherForActivityResult(CreateDocument(BackupFile.MIME)) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                val message =
                    guard("export", onError = {}) {
                        try {
                            BackupFile.write(context, uri, BackupFile.make(context, Instant.now()))
                            R.string.export_done
                        } catch (_: IOException) {
                            R.string.export_failed
                        }
                    }
                say(resources.getString(message ?: R.string.export_failed))
            }
        }
    val import =
        rememberLauncherForActivityResult(OpenDocument()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                val result =
                    guard("import", onError = {}) {
                        try {
                            BackupFile.read(context, uri, catalog)
                        } catch (_: IOException) {
                            BackupResult.Broken
                        }
                    }
                when (result) {
                    is BackupResult.Ready ->
                        if (BackupFile.stashPending(context, result.backup)) {
                            setWaiting(true)
                        } else {
                            say(resources.getString(R.string.import_broken))
                        }

                    BackupResult.TooNew -> say(resources.getString(R.string.import_too_new))

                    BackupResult.Broken, null -> say(resources.getString(R.string.import_broken))
                }
            }
        }

    SettingsRow(R.drawable.ic_upload, stringResource(R.string.export_title), stringResource(R.string.export_detail)) {
        export.launch("anyremote-${LocalDate.now()}.json")
    }
    SettingsRow(R.drawable.ic_download, stringResource(R.string.import_title), stringResource(R.string.import_detail)) {
        // Some file apps do not know .json, so any file can be picked, and is checked before use.
        import.launch(arrayOf("*/*"))
    }
    if (backup != null) {
        val done = stringResource(R.string.import_done)
        val failed = stringResource(R.string.something_wrong)
        ImportDialog(
            backup,
            onDismiss = {
                BackupFile.clearPending(context)
                setWaiting(false)
            }
        ) { replace ->
            // Cleared only after it worked, so a failure keeps the question for another try.
            guard("import", onError = { say(failed) }) {
                BackupFile.bringBack(context, backup, replace)
                BackupFile.clearPending(context)
                setWaiting(false)
                say(done)
            }
        }
    }
}

@Composable
internal fun ImportDialog(backup: Backup, onDismiss: () -> Unit, onImport: (replace: Boolean) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val count = pluralStringResource(R.plurals.remotes, backup.remotes.size, backup.remotes.size)
    val date =
        remember(backup, locale) {
            DateTimeFormatter
                .ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(locale)
                .format(backup.savedAt.atZone(ZoneId.systemDefault()))
        }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.import_found, count, date)) },
        text = { Text(stringResource(R.string.import_question)) },
        confirmButton = {
            AppTextButton(stringResource(R.string.import_add), { onImport(false) })
            AppTextButton(stringResource(R.string.import_replace), { onImport(true) }, danger = true)
        },
        dismissButton = { AppTextButton(stringResource(R.string.cancel), onDismiss) }
    )
}
