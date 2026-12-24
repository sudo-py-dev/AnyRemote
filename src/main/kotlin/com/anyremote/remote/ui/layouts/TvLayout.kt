package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.components.BackKey
import com.anyremote.remote.ui.components.ChannelKey
import com.anyremote.remote.ui.components.ControlShape
import com.anyremote.remote.ui.components.DPad
import com.anyremote.remote.ui.components.HomeKey
import com.anyremote.remote.ui.components.IconKey
import com.anyremote.remote.ui.components.MenuKey
import com.anyremote.remote.ui.components.MuteKey
import com.anyremote.remote.ui.components.NumberPad
import com.anyremote.remote.ui.components.PowerKey
import com.anyremote.remote.ui.components.VolumeKey
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
fun TvLayout(onKey: (RemoteKey) -> Unit) {
    val numbers = rememberSaveable { mutableStateOf(false) }
    val top: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.m)) {
            PowerKey({ onKey(RemoteKey.POWER) })
            Spacer(Modifier.weight(1f))
            IconKey(R.drawable.ic_input, stringResource(R.string.cd_source), { onKey(RemoteKey.SOURCE) })
            MuteKey(onKey)
        }
    }
    val sideways = isSideways()
    RemoteParts({
        if (!sideways) top()
        PadSwitch(numbers.value) { numbers.value = it }
        // The same height for both, so the keys below stay in their place.
        Box(Modifier.fillMaxWidth().height(KeySize.padHeight), Alignment.Center) {
            if (numbers.value) NumberPad(onKey) else DPad(onKey)
        }
    }) {
        if (sideways) top()
        KeyRow {
            BackKey(onKey)
            HomeKey(onKey)
            MenuKey(onKey)
        }
        KeyRow {
            VolumeKey(onKey)
            ChannelKey(onKey)
        }
    }
}

@Composable
private fun PadSwitch(numbers: Boolean, onChange: (Boolean) -> Unit) = SingleChoiceSegmentedButtonRow {
    listOf(false to R.string.dpad, true to R.string.num_pad).forEachIndexed { index, (value, label) ->
        SegmentedButton(
            selected = numbers == value,
            onClick = { onChange(value) },
            shape = SegmentedButtonDefaults.itemShape(index, count = 2, baseShape = ControlShape),
            modifier = Modifier.heightIn(min = Size.touchMin),
            label = { Text(stringResource(label)) }
        )
    }
}
