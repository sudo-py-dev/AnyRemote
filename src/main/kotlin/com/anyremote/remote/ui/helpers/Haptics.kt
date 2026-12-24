package com.anyremote.remote.ui.helpers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.service.AppSettings

/** The phone's own feedback, which needs no permission. Quiet when it is off in Settings. */
@Composable
fun rememberHaptics(): HapticFeedback {
    val settings by AppSettings.state.collectAsStateWithLifecycle()
    val phone = LocalHapticFeedback.current
    return remember(phone, settings.vibration) { if (settings.vibration) phone else NoHaptics }
}

private object NoHaptics : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}
