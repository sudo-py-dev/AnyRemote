package com.anyremote.remote.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.anyremote.remote.R
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.ir.IrResult
import com.anyremote.remote.service.RemoteSignals
import com.anyremote.remote.service.SavedRemotes
import kotlinx.coroutines.launch

/** What the person sees and does here, so the screen can be drawn without a phone that sends. */
data class MatchState(
    val codeset: Int,
    val codesets: Int,
    val sending: Boolean = false,
    /** The code set that was just sent, while we ask if the device answered. */
    val tested: Int? = null,
    /** Every generic code set was tried and none worked. */
    val exhausted: Boolean = false
)

internal fun codesets(remote: CatalogRemote): Int =
    if (remote.brand.profile != null || remote.device.id == DeviceIds.AC) 1 else IrCodebook.CODESET_COUNT

/** Generic codes are not this brand's own, also for an air conditioner with only one set. */
internal fun showsGenericNote(remote: CatalogRemote): Boolean = remote.brand.profile == null

/**
 * The code set to try after a No, or null when the generic sets are used up. Null shows the end
 * state instead of quietly starting again at the first set. A remote with its own codes has one
 * set, and a No there only means try that set again.
 */
internal fun afterNo(codeset: Int, codesets: Int, generic: Boolean): Int? = when {
    codeset < codesets -> codeset + 1
    generic -> null
    else -> codeset
}

@Composable
fun MatchIRScreen(remote: CatalogRemote, onSaved: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val signals = remember(remote) { RemoteSignals(context, remote) }
    val codesets = remember(remote) { codesets(remote) }
    val generic = showsGenericNote(remote)
    val (codeset, setCodeset) = rememberSaveable { mutableIntStateOf(1) }
    val (tested, setTested) = rememberSaveable { mutableStateOf<Int?>(null) }
    val (exhausted, setExhausted) = rememberSaveable { mutableStateOf(false) }
    val (sending, setSending) = remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    fun test() {
        if (sending) return
        setSending(true)
        scope.launch {
            try {
                val key = RemoteSignals.testKey(remote)
                val result =
                    if (remote.sendsAcState) {
                        signals.send(AcState(power = true, swing = false))
                    } else {
                        signals.send(key, codeset)
                    }
                if (result == IrResult.SENT) setTested(codeset)
                result.message?.let { snackbar.showSnackbar(resources.getString(it)) }
            } finally {
                setSending(false)
            }
        }
    }

    // The arrows only: a person who taps them sees the counter move, also past the last set.
    fun move(step: Int) = setCodeset((codeset - 1 + step).mod(codesets) + 1)

    MatchContent(
        remote,
        MatchState(codeset, codesets, sending, tested, exhausted),
        snackbar,
        onTest = ::test,
        onMove = ::move,
        onRetry = {
            setCodeset(1)
            setExhausted(false)
        },
        onBack = onBack
    )

    if (tested != null) {
        AnswerSheet(
            remote.brand.nameEn,
            noLabel = when {
                tested < codesets -> R.string.no_try_next
                generic -> R.string.no_does_not_work
                else -> R.string.no_try_again
            },
            onYes = {
                // Saved at once under its default name. Renaming waits in the remote's menu.
                SavedRemotes.setCodeset(context, remote.id, tested)
                SavedRemotes.save(context, remote.id)
                setTested(null)
                onSaved()
            },
            onNo = {
                setTested(null)
                val next = afterNo(tested, codesets, generic)
                if (next == null) setExhausted(true) else setCodeset(next)
            },
            onDismiss = { setTested(null) }
        )
    }
}
