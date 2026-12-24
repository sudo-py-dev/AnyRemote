package com.anyremote.remote.data

import android.content.Context
import com.anyremote.remote.crash.guard
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface CatalogState {
    data object Loading : CatalogState

    data class Ready(val catalog: Catalog) : CatalogState

    data object Failed : CatalogState
}

/** The catalog of remotes, read once from remote.json and then kept in memory. */
object RemoteDatabase {
    private val loading = Mutex()
    private val _state = MutableStateFlow<CatalogState>(CatalogState.Loading)
    val state = _state.asStateFlow()

    /** Null when remote.json could not be read. The next call tries again. */
    suspend fun load(context: Context, io: CoroutineDispatcher = Dispatchers.IO): Catalog? = loading.withLock {
        val current = _state.value
        if (current is CatalogState.Ready) return current.catalog
        guard("load catalog", onError = { _state.value = CatalogState.Failed }) {
            withContext(io) {
                val text = context.assets.open("remote.json").bufferedReader().use { it.readText() }
                parseCatalog(text).also { _state.value = CatalogState.Ready(it) }
            }
        }
    }
}
