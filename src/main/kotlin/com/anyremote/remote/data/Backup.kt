package com.anyremote.remote.data

import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IrCodebook
import java.time.DateTimeException
import java.time.Duration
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
private const val MAX_REMOTES = 1000
private const val MAX_SETTINGS = 64
private const val MAX_SETTING_CHARS = 256
private const val APP = "AnyRemote"
private const val VERSION = 1

/** A phone clock can be a little wrong, but a backup is never from next year. */
private val CLOCK_SKEW: Duration = Duration.ofDays(7)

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
fun readBackup(text: String, now: Instant = Instant.now()): BackupResult = try {
    if (text.length > MAX_BACKUP_CHARS) {
        BackupResult.Broken
    } else {
        val json = JSONObject(text)
        val version = json.get("version") as? Int ?: throw JSONException("Bad version")
        when {
            json.getString("app") != APP -> BackupResult.Broken
            version > VERSION -> BackupResult.TooNew
            version < 1 -> BackupResult.Broken
            else -> BackupResult.Ready(json.toBackup(now))
        }
    }
} catch (_: JSONException) {
    BackupResult.Broken
} catch (_: DateTimeException) {
    BackupResult.Broken
} catch (_: IllegalArgumentException) {
    BackupResult.Broken
}

/**
 * The whole backup is checked before a restore touches anything, also when it was
 * built in code and never went through [readBackup].
 */
internal fun Backup.requireValid(now: Instant = Instant.now()) {
    require(savedAt >= Instant.EPOCH && savedAt <= now.plus(CLOCK_SKEW)) { "Bad saved date" }
    require(remotes.size <= MAX_REMOTES) { "Too many remotes" }
    require(remotes.distinctBy { it.id }.size == remotes.size) { "Same remote twice" }
    require(settings.size <= MAX_SETTINGS) { "Too many settings" }
    require(settings.values.all { it.length <= MAX_SETTING_CHARS }) { "Setting too long" }
    remotes.forEach { it.requireValid() }
}

internal fun SavedRemote.requireValid() {
    require(codeset in 1..IrCodebook.CODESET_COUNT) { "Bad code set" }
    require(name == null || RemoteName.isValid(name)) { "Bad name" }
}

private fun JSONObject.toBackup(now: Instant): Backup {
    val settings = optJSONObject("settings") ?: JSONObject()
    val backup = Backup(
        savedAt = Instant.parse(getString("savedAt")),
        remotes = getJSONArray("remotes").readList { getJSONObject(it).toRemote() }.distinctBy { it.id },
        settings = settings.keys().asSequence().associateWith { key ->
            settings.get(key) as? String ?: throw JSONException("Bad setting")
        }
    )
    backup.requireValid(now)
    return backup
}

private fun JSONObject.toRemote(): SavedRemote {
    val name = if (has("name")) getString("name") else null
    val remote = SavedRemote(
        id = RemoteId(getInt("device"), getInt("brand")),
        name = name,
        codeset = optInt("codeset", 1),
        ac = if (has("ac")) requireNotNull(AcState.parse(getString("ac"))) { "Bad state" } else null
    )
    remote.requireValid()
    return remote
}
