package com.anyremote.remote.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.AppTextButton
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Space
import com.anyremote.remote.update.Release

@Composable
internal fun NoEmitterCard(onDismiss: () -> Unit) = NoticeCard(
    R.drawable.ic_warning,
    stringResource(R.string.ir_sensor_missing_title),
    stringResource(R.string.ir_sensor_missing_message),
    MaterialTheme.colorScheme.errorContainer,
    MaterialTheme.colorScheme.onErrorContainer
) {
    AppTextButton(stringResource(R.string.ir_sensor_missing_action), onDismiss)
}

/** The browser downloads the file, and Android asks before it installs. */
@Composable
internal fun UpdateCard(release: Release, onDownload: () -> Unit, onLater: () -> Unit) = NoticeCard(
    R.drawable.ic_mobile_arrow_down,
    stringResource(R.string.update_available, release.version),
    release.whatIsNew.ifEmpty { null },
    MaterialTheme.colorScheme.surfaceContainer,
    MaterialTheme.colorScheme.onSurface
) {
    AppTextButton(stringResource(R.string.later), onLater)
    AppTextButton(stringResource(R.string.update_download), onDownload)
}

@Composable
private fun NoticeCard(
    @DrawableRes icon: Int,
    title: String,
    text: String?,
    color: Color,
    contentColor: Color,
    actions: @Composable () -> Unit
) = Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, color, contentColor) {
    Column(Modifier.padding(start = Space.l, end = Space.l, top = Space.l, bottom = Space.s)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.l)) {
            Icon(painterResource(icon), contentDescription = null)
            Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (text != null) Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
        FlowRow(Modifier.fillMaxWidth(), Arrangement.End) { actions() }
    }
}
