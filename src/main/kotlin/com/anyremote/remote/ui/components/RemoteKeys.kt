package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.Fade
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
fun IconKey(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = KeySize.normal,
    enabled: Boolean = true,
    repeat: Boolean = false
) = RemoteButton(onClick, modifier.size(size), enabled = enabled, repeat = repeat) {
    Icon(painterResource(icon), label, Modifier.size(Size.icon))
}

/** Red, so it is found first. Grey only when the app knows that the device is off. */
@Composable
fun PowerKey(onClick: () -> Unit, modifier: Modifier = Modifier, active: Boolean = true, size: Dp = KeySize.normal) {
    val scheme = MaterialTheme.colorScheme
    RemoteButton(
        onClick,
        modifier.size(size),
        container = if (active) scheme.errorContainer else scheme.surfaceContainerHighest,
        contentColor = if (active) scheme.onErrorContainer else scheme.onSurfaceVariant
    ) {
        Icon(
            painterResource(R.drawable.ic_power_settings_new),
            stringResource(R.string.cd_power),
            Modifier.size(if (size >= KeySize.large) Size.iconLarge else Size.icon)
        )
    }
}

/** A key with a word on it. It grows with large text, so nothing is cut. */
@Composable
fun TextKey(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    enabled: Boolean = true,
    repeat: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val filled = selected == true
    RemoteButton(
        onClick,
        modifier.heightIn(min = KeySize.normal).semantics { if (selected != null) this.selected = selected },
        shape = ControlShape,
        enabled = enabled,
        container = if (filled) scheme.primary else scheme.surfaceContainerHighest,
        contentColor = if (filled) scheme.onPrimary else scheme.onSurface,
        repeat = repeat
    ) {
        Text(
            text,
            Modifier.padding(Space.s),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}

/** A round key with its name below. It is filled while it is on. */
@Composable
fun OptionKey(
    @DrawableRes icon: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.widthIn(min = KeySize.option),
        verticalArrangement = Arrangement.spacedBy(Space.xs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RemoteButton(
            onClick,
            Modifier.size(KeySize.normal).semantics {
                contentDescription = label
                this.selected = selected
            },
            enabled = enabled,
            container = if (selected) scheme.primary else scheme.surfaceContainerHighest,
            contentColor = if (selected) scheme.onPrimary else scheme.onSurfaceVariant
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(Size.icon))
        }
        Text(
            label,
            Modifier.clearAndSetSemantics {},
            color =
                when {
                    !enabled -> scheme.onSurface.copy(Fade.DISABLED_CONTENT)
                    selected -> scheme.primary
                    else -> scheme.onSurfaceVariant
                },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable fun BackKey(onKey: (RemoteKey) -> Unit) =
    IconKey(R.drawable.ic_arrow_back, stringResource(R.string.back), { onKey(RemoteKey.BACK) })

@Composable fun HomeKey(onKey: (RemoteKey) -> Unit) =
    IconKey(R.drawable.ic_home, stringResource(R.string.cd_home), { onKey(RemoteKey.HOME) })

@Composable fun MenuKey(onKey: (RemoteKey) -> Unit) =
    IconKey(R.drawable.ic_menu, stringResource(R.string.cd_menu), { onKey(RemoteKey.MENU) })

@Composable fun MuteKey(onKey: (RemoteKey) -> Unit, size: Dp = KeySize.normal) =
    IconKey(R.drawable.ic_volume_off, stringResource(R.string.cd_mute), { onKey(RemoteKey.MUTE) }, size = size)
