package com.anyremote.remote.service

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.CatalogState
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.RemoteName
import com.anyremote.remote.data.SavedRemote
import com.anyremote.remote.data.requireValid
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.widget.RemoteWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The remotes on the first screen. Every change is one step, so two changes at once lose nothing. */
object SavedRemotes {
    private const val KEY_SAVED = "favorites_list"
    private const val KEY_LAST_USED = "last_used_remote"

    private val _remotes = MutableStateFlow<List<SavedRemote>>(emptyList())
    val remotes = _remotes.asStateFlow()

    fun init(context: Context) = synchronized(this) { _remotes.value = read(AppSettings.prefs(context)) }

    fun isSaved(context: Context, id: RemoteId) = id in savedIds(AppSettings.prefs(context))

    /** The code set the person confirmed, also for a remote that is only being tried. */
    fun codeset(context: Context, id: RemoteId) =
        cleanCodeset(AppSettings.prefs(context).safeInt("codeset_$id", 1))

    fun acState(context: Context, id: RemoteId): AcState? =
        AppSettings.prefs(context).safeString("ac_$id")?.let(AcState::parse)

    /**
     * The remote for the widget: the one used last, or else the first one.
     * Remotes the catalog does not know are skipped, so one stale id cannot
     * hide every other remote. Without a loaded catalog nothing is skipped.
     */
    fun lastUsed(
        context: Context,
        catalog: Catalog? = (RemoteDatabase.state.value as? CatalogState.Ready)?.catalog
    ): SavedRemote? {
        val prefs = AppSettings.prefs(context)
        val saved = read(prefs).filter { catalog == null || catalog.find(it.id) != null }
        val last = prefs.safeString(KEY_LAST_USED)
        return saved.firstOrNull { it.id.toString() == last } ?: saved.firstOrNull()
    }

    fun save(context: Context, id: RemoteId) {
        change(context, commit = true) { putStringSet(KEY_SAVED, texts(savedIds(it) + id)) }
        ShortcutHelper.syncSavedShortcut(context, id)
    }

    /** Keeps the name and the code set, so Undo brings back the same remote. */
    fun remove(context: Context, id: RemoteId) {
        change(context, commit = true) { putStringSet(KEY_SAVED, texts(savedIds(it) - id)) }
        ShortcutHelper.syncSavedShortcut(context, id)
    }

    fun rename(context: Context, id: RemoteId, name: String) {
        if (!RemoteName.isValid(name)) return
        change(context) { putString("name_$id", name.trim()) }
        ShortcutHelper.renameShortcut(context, id, name.trim())
    }

    fun setCodeset(context: Context, id: RemoteId, codeset: Int) {
        if (codeset !in 1..IrCodebook.CODESET_COUNT) return
        change(context) { putInt("codeset_$id", codeset) }
    }

    /** Through change, so the list and an export see the new state at once. */
    fun setAcState(context: Context, id: RemoteId, state: AcState) =
        change(context) { putString("ac_$id", state.toText()) }

    fun setLastUsed(context: Context, id: RemoteId) = change(context) { putString(KEY_LAST_USED, id.toString()) }

    /** Puts the remotes of a backup next to the saved ones, or in their place. All of them, or none. */
    fun import(context: Context, imported: List<SavedRemote>, replace: Boolean) {
        imported.forEach { it.requireValid() }
        val before = savedIds(AppSettings.prefs(context))
        change(context, commit = true) { prefs ->
            val kept = if (replace) emptySet() else savedIds(prefs)
            putStringSet(KEY_SAVED, texts(kept + imported.map { it.id }))
            imported.filter { it.id !in kept }.forEach { write(it) }
        }
        (before + imported.map { it.id }).forEach { ShortcutHelper.syncSavedShortcut(context, it) }
    }

    private fun SharedPreferences.Editor.write(remote: SavedRemote) {
        if (remote.name == null) remove("name_${remote.id}") else putString("name_${remote.id}", remote.name)
        if (remote.ac == null) remove("ac_${remote.id}") else putString("ac_${remote.id}", remote.ac.toText())
        putInt("codeset_${remote.id}", remote.codeset)
    }

    /** Commit for what a person made or removed, so it is on disk before anything can die. */
    private fun change(
        context: Context,
        commit: Boolean = false,
        edit: SharedPreferences.Editor.(SharedPreferences) -> Unit
    ) {
        synchronized(this) {
            val prefs = AppSettings.prefs(context)
            prefs.edit(commit = commit) { edit(prefs) }
            _remotes.value = read(prefs)
        }
        RemoteWidgetProvider.refresh(context)
    }

    private fun texts(ids: Set<RemoteId>) = ids.map { it.toString() }.toSet()

    private fun savedIds(prefs: SharedPreferences): Set<RemoteId> =
        prefs.safeStringSet(KEY_SAVED).mapNotNull(RemoteId::parse).toSet()

    /** A damaged code set or name reads as the plain remote, never as a crash or a strange value. */
    private fun cleanCodeset(codeset: Int) = if (codeset in 1..IrCodebook.CODESET_COUNT) codeset else 1

    private fun cleanName(name: String?) = name?.trim()?.takeIf(RemoteName::isValid)

    private fun read(prefs: SharedPreferences): List<SavedRemote> =
        savedIds(prefs).sortedWith(compareBy({ it.device }, { it.brand })).map { id ->
            SavedRemote(
                id = id,
                name = cleanName(prefs.safeString("name_$id")),
                codeset = cleanCodeset(prefs.safeInt("codeset_$id", 1)),
                ac = prefs.safeString("ac_$id")?.let(AcState::parse)
            )
        }
}
