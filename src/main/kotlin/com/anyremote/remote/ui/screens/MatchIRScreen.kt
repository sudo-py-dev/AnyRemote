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
    val tested: Int? = null
)

internal fun codesets(remote: CatalogRemote): Int =
    if (remote.brand.profile != null || remote.device.id == DeviceIds.AC) 1 else IrCodebook.CODESET_COUNT

@Composable
fun MatchIRScreen(remote: CatalogRemote, onSaved: () -> Unit, onTryOnly: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val signals = remember(remote) { RemoteSignals(context, remote) }
    val codesets = remember(remote) { codesets(remote) }
    val (codeset, setCodeset) = rememberSaveable { mutableIntStateOf(1) }
    val (tested, setTested) = rememberSaveable { mutableStateOf<Int?>(null) }
    val (works, setWorks) = rememberSaveable { mutableStateOf(false) }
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

    // After the last code set comes the first one again.
    fun move(step: Int) = setCodeset((codeset - 1 + step).mod(codesets) + 1)

    MatchContent(
        remote,
        MatchState(codeset, codesets, sending, tested),
        snackbar,
        onTest = ::test,
        onMove = ::move,
        onBack = onBack
    )

    if (tested != null) {
        AnswerSheet(
            remote.brand.nameEn,
            more = codesets > 1,
            onYes = {
                SavedRemotes.setCodeset(context, remote.id, tested)
                setTested(null)
                setWorks(true)
            },
            onNo = {
                setTested(null)
                move(1)
            },
            onDismiss = { setTested(null) }
        )
    }
    if (works) {
        SaveDialog(
            onSave = {
                SavedRemotes.save(context, remote.id)
                onSaved()
            },
            onTryOnly = onTryOnly,
            onDismiss = { setWorks(false) }
        )
    }
}
