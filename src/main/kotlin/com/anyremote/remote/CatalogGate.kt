package com.anyremote.remote

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.CatalogState
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.LateLoading
import com.anyremote.remote.ui.components.Message
import kotlinx.coroutines.launch

/** Nothing works without the catalog, so this waits for it, or says that it could not be read. */
@Composable
fun CatalogGate(content: @Composable (Catalog) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by RemoteDatabase.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { RemoteDatabase.load(context) }
    CatalogStates(state, onRetry = { scope.launch { RemoteDatabase.load(context) } }, content)
}

@Composable
internal fun CatalogStates(state: CatalogState, onRetry: () -> Unit, content: @Composable (Catalog) -> Unit) =
    when (state) {
        is CatalogState.Ready -> content(state.catalog)

        CatalogState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { LateLoading() }

        CatalogState.Failed ->
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Message(
                    R.drawable.ic_error,
                    stringResource(R.string.db_load_error),
                    tint = MaterialTheme.colorScheme.error
                ) {
                    AppButton(stringResource(R.string.try_again), onRetry)
                }
            }
    }
