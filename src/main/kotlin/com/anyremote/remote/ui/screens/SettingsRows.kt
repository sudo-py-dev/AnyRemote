package com.anyremote.remote.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.BackTopBar
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

/** The same cards and rows in Settings and About. */
@Composable
internal fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    snackbar: SnackbarHostState,
    content: @Composable ColumnScope.() -> Unit
) = Scaffold(
    topBar = { BackTopBar(title, onBack) },
    snackbarHost = { SnackbarHost(snackbar) }
) { edges ->
    Box(
        Modifier.fillMaxSize().padding(edges).verticalScroll(rememberScrollState()),
        Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = Size.contentMax)
                .fillMaxWidth()
                .padding(start = Space.l, end = Space.l, bottom = Space.xl),
            content = content
        )
    }
}

@Composable
internal fun SettingsGroup(title: String, rows: @Composable ColumnScope.() -> Unit) = Column {
    Text(
        title,
        Modifier.padding(start = Space.l, top = Space.l, bottom = Space.s).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall
    )
    SettingsCard(rows)
}

@Composable
internal fun SettingsCard(rows: @Composable ColumnScope.() -> Unit) =
    Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainer) {
        Column(content = rows)
    }

/** Opens something. The value now is under the title. What leaves the app ends with another arrow. */
@Composable
internal fun SettingsRow(
    @DrawableRes icon: Int,
    title: String,
    value: String? = null,
    @DrawableRes end: Int = R.drawable.ic_chevron_right,
    enabled: Boolean = true,
    onClick: () -> Unit
) = ListItem(
    onClick = onClick,
    enabled = enabled,
    leadingContent = { Icon(painterResource(icon), contentDescription = null) },
    supportingContent = value?.let { { Text(it) } },
    trailingContent = { Icon(painterResource(end), contentDescription = null) },
    colors = settingsRowColors()
) {
    Text(title)
}

/** The whole row is the switch, so it is easy to press and TalkBack reads one thing. */
@Composable
internal fun SettingsSwitch(
    @DrawableRes icon: Int,
    title: String,
    on: Boolean,
    value: String? = null,
    onChange: (Boolean) -> Unit
) = ListItem(
    checked = on,
    onCheckedChange = onChange,
    leadingContent = { Icon(painterResource(icon), contentDescription = null) },
    supportingContent = value?.let { { Text(it) } },
    trailingContent = { Switch(on, onCheckedChange = null) },
    colors = settingsRowColors()
) {
    Text(title)
}

/** Without this, Material paints the whole row in the accent color when its switch is on. */
@Composable
internal fun settingsRowColors() = ListItemDefaults.colors(
    containerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    selectedContainerColor = Color.Transparent,
    selectedContentColor = MaterialTheme.colorScheme.onSurface,
    selectedLeadingContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedSupportingContentColor = MaterialTheme.colorScheme.onSurfaceVariant
)
