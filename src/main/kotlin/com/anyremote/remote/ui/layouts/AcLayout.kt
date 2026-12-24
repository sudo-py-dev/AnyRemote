package com.anyremote.remote.ui.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

/** An air conditioner gets its whole state with each press, so every panel shows and changes one. */
@Composable
fun AcLayout(
    state: AcState,
    onChange: (AcState) -> Unit,
    modifier: Modifier = Modifier,
    protocol: AcProtocol = AcProtocol.GREE,
    hasOption: (String) -> Boolean = { true }
) = BoxWithConstraints(modifier, Alignment.TopCenter) {
    val twoColumns = maxWidth >= Size.contentMax
    val dial = if (maxHeight < Size.contentMax) KeySize.dialSmall else KeySize.dial
    val gap = Arrangement.spacedBy(Space.m)
    val page =
        Modifier
            .widthIn(max = if (twoColumns) Size.twoPanes else Size.contentMax)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.l, vertical = Space.s)
    if (twoColumns) {
        Row(page, gap) {
            Column(Modifier.weight(1f), gap) {
                TemperaturePanel(state, protocol, dial, onChange)
            }
            Column(Modifier.weight(1f), gap) {
                ModePanel(state, onChange)
                FanSpeedPanel(state, onChange)
                if (protocol != AcProtocol.AMCOR) AirflowPanel(state, protocol, hasOption, onChange)
            }
        }
    } else {
        Column(page, gap) {
            TemperaturePanel(state, protocol, dial, onChange)
            ModePanel(state, onChange)
            FanSpeedPanel(state, onChange)
            if (protocol != AcProtocol.AMCOR) AirflowPanel(state, protocol, hasOption, onChange)
        }
    }
}
