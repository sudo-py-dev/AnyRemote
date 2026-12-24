package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Space

/** Up and down on one tall key, such as volume. Both go on while the finger stays. */
@Composable
private fun RockerKey(label: String, up: Half, down: Half, onKey: (RemoteKey) -> Unit) = Column(
    Modifier
        .width(IntrinsicSize.Min)
        .widthIn(min = KeySize.large)
        .heightIn(min = KeySize.rockerHeight)
        .clip(MaterialTheme.shapes.large)
        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    horizontalAlignment = Alignment.CenterHorizontally
) {
    RockerHalf(up, onKey)
    Text(
        label,
        Modifier.padding(horizontal = Space.s),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge
    )
    RockerHalf(down, onKey)
}

private class Half(val key: RemoteKey, @DrawableRes val icon: Int, val label: String)

@Composable
private fun RockerHalf(half: Half, onKey: (RemoteKey) -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        Modifier
            .fillMaxWidth()
            .height(KeySize.large)
            .remoteKeyClick({ onKey(half.key) }, enabled = true, repeat = true, interactions = interactions),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(half.icon), half.label)
    }
}

@Composable
fun VolumeKey(onKey: (RemoteKey) -> Unit) = RockerKey(
    stringResource(R.string.vol),
    Half(RemoteKey.VOLUME_UP, R.drawable.ic_add, stringResource(R.string.cd_volume_up)),
    Half(RemoteKey.VOLUME_DOWN, R.drawable.ic_remove, stringResource(R.string.cd_volume_down)),
    onKey
)

@Composable
fun ChannelKey(onKey: (RemoteKey) -> Unit) = RockerKey(
    stringResource(R.string.ch),
    Half(RemoteKey.CHANNEL_UP, R.drawable.ic_keyboard_arrow_up, stringResource(R.string.cd_channel_up)),
    Half(RemoteKey.CHANNEL_DOWN, R.drawable.ic_keyboard_arrow_down, stringResource(R.string.cd_channel_down)),
    onKey
)
