package com.anyremote.remote.data

import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IrCodebook
import java.time.DateTimeException
import java.time.Instant
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** What the person made: a remote, its own name, and the code set and state that work with it. */
data class SavedRemote(val id: RemoteId, val name: String? = null, val codeset: Int = 1, val ac: AcState? = null)

data class Backup(val savedAt: Instant, val remotes: List<SavedRemote>, val settings: Map<String, String> = emptyMap())

sealed interface BackupResult {
    data class Ready(val backup: Backup) : BackupResult

    data object TooNew : BackupResult

    data object Broken : BackupResult
}

internal const val MAX_BACKUP_CHARS = 1024 * 1024
private const val APP = "AnyRemote"
private const val VERSION = 1

fun writeBackup(backup: Backup): String = JSONObject()
    .put("app", APP)
    .put("version", VERSION)
    .put("savedAt", backup.savedAt.toString())
    .put("remotes", JSONArray(backup.remotes.map { it.toJson() }))
    .put("settings", JSONObject(backup.settings))
    .toString(2)

private fun SavedRemote.toJson() = JSONObject()
    .put("device", id.device)
    .put("brand", id.brand)
    .put("codeset", codeset)
    .putOpt("name", name)
    .putOpt("ac", ac?.toText())

/** Only reads and checks. Nothing changes before the whole file is known to be good. */
fun readBackup(text: String): BackupResult = try {
    val json = JSONObject(text)
    when {
        json.getString("app") != APP -> BackupResult.Broken
        json.getInt("version") > VERSION -> BackupResult.TooNew
        else -> BackupResult.Ready(json.toBackup())
    }
} catch (_: JSONException) {
    BackupResult.Broken
} catch (_: DateTimeException) {
    BackupResult.Broken
} catch (_: IllegalArgumentException) {
    BackupResult.Broken
}

private fun JSONObject.toBackup(): Backup {
    val settings = optJSONObject("settings") ?: JSONObject()
    return Backup(
        savedAt = Instant.parse(getString("savedAt")),
        remotes = getJSONArray("remotes").readList { getJSONObject(it).toRemote() }.distinctBy { it.id },
        settings = settings.keys().asSequence().associateWith { settings.getString(it) }
    )
}

private fun JSONObject.toRemote(): SavedRemote {
    val name = if (has("name")) getString("name") else null
    require(name == null || RemoteName.isValid(name)) { "Bad name" }
    return SavedRemote(
        id = RemoteId(getInt("device"), getInt("brand")),
        name = name,
        codeset = optInt("codeset", 1).also { require(it in 1..IrCodebook.CODESET_COUNT) { "Bad code set" } },
        ac = if (has("ac")) requireNotNull(AcState.parse(getString("ac"))) { "Bad state" } else null
    )
}
