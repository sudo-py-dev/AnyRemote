package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.AppOutlinedButton
import com.anyremote.remote.ui.components.AppTextButton
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.helpers.rememberHaptics
import com.anyremote.remote.ui.theme.Space

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnswerSheet(brand: String, more: Boolean, onYes: () -> Unit, onNo: () -> Unit, onDismiss: () -> Unit) =
    ModalBottomSheet(onDismiss) { Answer(brand, more, onYes, onNo) }

@Composable
internal fun Answer(brand: String, more: Boolean, onYes: () -> Unit, onNo: () -> Unit) {
    val haptic = rememberHaptics()
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = Space.xl, end = Space.xl, bottom = Space.xl),
        Arrangement.spacedBy(Space.m),
        Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.did_device_respond_detail, brand),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        AppButton(
            stringResource(R.string.yes_it_works),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onYes()
            },
            Modifier.fillMaxWidth()
        )
        AppOutlinedButton(
            stringResource(if (more) R.string.no_try_next else R.string.no_try_again),
            onNo,
            Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun SaveDialog(onSave: () -> Unit, onTryOnly: () -> Unit, onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(painterResource(R.drawable.ic_check_circle), contentDescription = null) },
    title = { Text(stringResource(R.string.save_remote_dialog_title), textAlign = TextAlign.Center) },
    text = { Text(stringResource(R.string.save_remote_dialog_text)) },
    confirmButton = { AppTextButton(stringResource(R.string.save), onSave) },
    dismissButton = { AppTextButton(stringResource(R.string.just_test_controller), onTryOnly) }
)
