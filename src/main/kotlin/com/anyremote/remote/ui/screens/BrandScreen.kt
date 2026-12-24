package com.anyremote.remote.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.anyremote.remote.R
import com.anyremote.remote.crash.Browsers
import com.anyremote.remote.data.Brand
import com.anyremote.remote.data.BrandSearchIndex
import com.anyremote.remote.data.DeviceType
import com.anyremote.remote.data.MAX_BRAND_QUERY_LENGTH
import com.anyremote.remote.data.limitCodePoints
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.BackTopBar
import com.anyremote.remote.ui.components.Message
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.helpers.localizedName
import com.anyremote.remote.ui.theme.Size
import java.net.URLEncoder
import kotlinx.coroutines.launch

// .github/ISSUE_TEMPLATE/remote_request.yml; "brand" is the id of its brand field.
private const val REMOTE_REQUEST_URL =
    "https://github.com/sudo-py-dev/AnyRemote/issues/new?template=remote_request.yml"

/** The form for asking for a remote, with the searched brand filled in. */
internal fun remoteRequestUrl(brand: String): String {
    fun encode(text: String) = URLEncoder.encode(text, Charsets.UTF_8.name())
    val name = brand.trim()
    return "$REMOTE_REQUEST_URL&title=${encode("Remote: $name")}&brand=${encode(name)}"
}

@Composable
fun BrandScreen(device: DeviceType, onPick: (Brand) -> Unit, onBack: () -> Unit) {
    val (text, setText) = rememberSaveable { mutableStateOf("") }
    val query = text.trim()
    val index = remember(device) { BrandSearchIndex(device) }
    val found = remember(index, query) { index.search(query) }
    val focus = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    BackHandler(enabled = text.isNotEmpty()) { setText("") }

    Scaffold(
        topBar = { BackTopBar(device.localizedName(), onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { edges ->
        Column(
            Modifier.fillMaxSize().padding(edges).imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SearchField(text, { setText(it.limitCodePoints(MAX_BRAND_QUERY_LENGTH)) }) { focus.clearFocus() }
            val pick: (Brand) -> Unit = {
                focus.clearFocus()
                onPick(it)
            }
            when {
                query.isEmpty() -> BrandList(index.alphabetical, pick)
                found.isEmpty() -> NothingFound(query, snackbar)
                else -> FoundBrands(found, query, pick)
            }
        }
    }
}

/** A new search starts at its best answer, at the top. */
@Composable
private fun FoundBrands(found: List<Brand>, query: String, onPick: (Brand) -> Unit) {
    val list = rememberLazyListState()
    LaunchedEffect(query) { list.scrollToItem(0) }
    LazyColumn(Modifier.widthIn(max = Size.contentMax).fillMaxSize(), list) {
        items(found, key = { it.id }) { BrandRow(it, onPick) }
    }
}

@Composable
private fun NothingFound(query: String, snackbar: SnackbarHostState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val request = stringResource(R.string.request_brand)
    val linkFailed = stringResource(R.string.about_link_error)
    // Scrolls, so the button stays in reach when the keyboard is open.
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Message(
            R.drawable.ic_search_off,
            stringResource(R.string.no_brands_found),
            detail = stringResource(R.string.no_brands_hint)
        ) {
            AppButton(
                request,
                onClick = {
                    // A browser, because the GitHub app does not fill in the form.
                    if (!Browsers.open(context, remoteRequestUrl(query).toUri(), request)) {
                        scope.launch { snackbar.showSnackbar(linkFailed) }
                    }
                },
                icon = R.drawable.ic_open_in_new
            )
        }
    }
}
