package com.anyremote.remote.update

import com.anyremote.remote.data.readTextUpTo
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** A newer version. The link is always to this app's own repository, whatever the answer says. */
data class Release(val version: String, val whatIsNew: String) {
    val link
        get() = "https://github.com/$REPO/releases/download/v$version/AnyRemote-$version.apk"
}

private const val REPO = "sudo-py-dev/AnyRemote"
private const val MAX_ANSWER_BYTES = 1024 * 1024
private const val MAX_LINE = 140
private const val TIMEOUT_MS = 10_000
private val versionPattern = Regex("[0-9]{1,9}\\.[0-9]{1,9}\\.[0-9]{1,9}")

internal object GitHubUpdates {
    /** Null when the installed version is the newest. Throws an IOException with no internet. */
    suspend fun newerThan(installed: String, io: CoroutineDispatcher = Dispatchers.IO): Release? = withContext(io) {
        try {
            readRelease(ask("https://api.github.com/repos/$REPO/releases/latest"), installed)
        } catch (e: JSONException) {
            throw IOException("GitHub gave a strange answer", e)
        }
    }

    /** No internet in here, so it is easy to test. */
    internal fun readRelease(answer: String, installed: String): Release? {
        val json = JSONObject(answer)
        val version = json.getString("tag_name").removePrefix("v")
        if (json.optBoolean("draft") || json.optBoolean("prerelease")) return null
        if (!isNewer(version, installed)) return null
        val assets = json.getJSONArray("assets")
        val names = List(assets.length()) { assets.getJSONObject(it).getString("name") }
        if ("AnyRemote-$version.apk" !in names) return null
        return Release(version, firstPoint(json.optString("body")))
    }

    private fun firstPoint(notes: String): String = notes
        .lineSequence()
        .map { it.trim() }
        .firstOrNull { it.startsWith("- ") }
        ?.removePrefix("- ")
        ?.take(MAX_LINE)
        .orEmpty()

    internal fun isNewer(latest: String, installed: String): Boolean {
        val new = numbers(latest) ?: return false
        val old = numbers(installed) ?: return false
        return new.zip(old).firstOrNull { (a, b) -> a != b }?.let { (a, b) -> a > b } ?: false
    }

    private fun numbers(version: String): List<Int>? =
        version.takeIf(versionPattern::matches)?.split('.')?.map(String::toInt)

    private fun ask(address: String): String {
        val connection = URL(address).openConnection() as HttpsURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        try {
            val status = connection.responseCode
            if (status != HttpsURLConnection.HTTP_OK) throw IOException("GitHub answered $status")
            return connection.inputStream.use { it.readTextUpTo(MAX_ANSWER_BYTES) }
        } finally {
            connection.disconnect()
        }
    }
}
