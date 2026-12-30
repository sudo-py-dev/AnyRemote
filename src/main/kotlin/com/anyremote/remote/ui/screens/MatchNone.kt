package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.anyremote.remote.R
import com.anyremote.remote.crash.Browsers
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.AppOutlinedButton
import com.anyremote.remote.ui.components.Message
import com.anyremote.remote.ui.theme.Space
import kotlinx.coroutines.launch

/** Every generic code set was tried. Says so, gives the tips, and offers a way on. */
@Composable
internal fun MatchNone(remote: CatalogRemote, snackbar: SnackbarHostState, onRetry: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val request = stringResource(R.string.request_brand)
    val linkFailed = stringResource(R.string.about_link_error)
    Message(
        R.drawable.ic_search_off,
        stringResource(R.string.match_none_title, remote.brand.nameEn),
        detail = stringResource(R.string.match_none_tips)
    ) {
        Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m)) {
            AppButton(stringResource(R.string.try_again), onRetry, Modifier.fillMaxWidth())
            AppOutlinedButton(
                request,
                onClick = {
                    // A browser, because the GitHub app does not fill in the form.
                    if (!Browsers.open(context, remoteRequestUrl(remote.brand.nameEn).toUri(), request)) {
                        scope.launch { snackbar.showSnackbar(linkFailed) }
                    }
                },
                Modifier.fillMaxWidth(),
                icon = R.drawable.ic_open_in_new
            )
        }
    }
}
