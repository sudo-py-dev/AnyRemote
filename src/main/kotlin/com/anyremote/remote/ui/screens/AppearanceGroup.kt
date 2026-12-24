package com.anyremote.remote.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anyremote.remote.R
import com.anyremote.remote.service.AppLocale
import com.anyremote.remote.service.AppSettings
import com.anyremote.remote.service.Appearance
import com.anyremote.remote.ui.components.AppTextButton
import com.anyremote.remote.ui.components.ControlShape
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
internal fun AppearanceGroup() {
    val context = LocalContext.current
    val settings by AppSettings.state.collectAsStateWithLifecycle()
    val (choosing, setChoosing) = rememberSaveable { mutableStateOf(false) }
    // Read again after a change in the phone's own settings, which restarts this screen.
    val language = remember { AppLocale.chosen(context) }
    val samePhone = stringResource(R.string.theme_system)
    SettingsGroup(stringResource(R.string.appearance)) {
        ThemeRow(settings.appearance) { choice -> AppSettings.change(context) { it.copy(appearance = choice) } }
        SettingsRow(
            R.drawable.ic_language,
            stringResource(R.string.language_selection),
            language?.let(AppLocale::nameOf) ?: samePhone
        ) { setChoosing(true) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SettingsSwitch(
                R.drawable.ic_palette,
                stringResource(R.string.dynamic_color),
                settings.dynamicColor,
                stringResource(R.string.dynamic_color_subtitle)
            ) { on -> AppSettings.change(context) { it.copy(dynamicColor = on) } }
        }
    }
    if (choosing) {
        LanguageDialog(language, onDismiss = { setChoosing(false) }) {
            setChoosing(false)
            if (it != language) AppLocale.choose(context, it)
        }
    }
}

@Composable
private fun ThemeRow(choice: Appearance, onChoose: (Appearance) -> Unit) {
    val (open, setOpen) = remember { mutableStateOf(false) }
    Box {
        SettingsRow(
            R.drawable.ic_contrast,
            stringResource(R.string.dark_light_mode),
            stringResource(choice.label),
            R.drawable.ic_keyboard_arrow_down
        ) { setOpen(true) }
        DropdownMenu(open, { setOpen(false) }, offset = DpOffset(Space.xl, Space.xs), shape = ControlShape) {
            Appearance.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label)) },
                    onClick = {
                        setOpen(false)
                        onChoose(option)
                    },
                    modifier = Modifier.semantics { selected = option == choice },
                    trailingIcon = {
                        if (option == choice) Icon(painterResource(R.drawable.ic_check), contentDescription = null)
                    }
                )
            }
        }
    }
}

@Composable
internal fun LanguageDialog(chosen: String?, onDismiss: () -> Unit, onChoose: (String?) -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.language_selection)) },
    text = {
        LazyColumn(Modifier.selectableGroup()) {
            items(listOf(null) + AppLocale.languages) { language ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = Size.rowMin)
                        .selectable(language == chosen, role = Role.RadioButton) { onChoose(language) },
                    Arrangement.spacedBy(Space.l),
                    Alignment.CenterVertically
                ) {
                    RadioButton(language == chosen, onClick = null)
                    Text(
                        language?.let(AppLocale::nameOf) ?: stringResource(R.string.theme_system),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    },
    confirmButton = { AppTextButton(stringResource(R.string.cancel), onDismiss) }
)
