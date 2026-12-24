package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.anyremote.remote.R
import com.anyremote.remote.data.DeviceType
import com.anyremote.remote.ui.components.BackTopBar
import com.anyremote.remote.ui.components.Badge
import com.anyremote.remote.ui.helpers.icon
import com.anyremote.remote.ui.helpers.localizedName
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
fun DeviceTypeScreen(devices: List<DeviceType>, onPick: (DeviceType) -> Unit, onBack: () -> Unit) =
    Scaffold(topBar = { BackTopBar(stringResource(R.string.select_device_type), onBack) }) { edges ->
        LazyVerticalGrid(
            GridCells.Adaptive(Size.tileMin),
            Modifier.fillMaxSize().padding(edges),
            contentPadding = PaddingValues(Space.l),
            verticalArrangement = Arrangement.spacedBy(Space.m),
            horizontalArrangement = Arrangement.spacedBy(Space.m)
        ) {
            items(devices.filter { it.brands.isNotEmpty() }, key = { it.id }) { device ->
                DeviceCard(device) { onPick(device) }
            }
        }
    }

@Composable
private fun DeviceCard(device: DeviceType, onClick: () -> Unit) = Surface(
    onClick,
    Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainer
) {
    Column(
        Modifier.padding(horizontal = Space.m, vertical = Space.l),
        Arrangement.spacedBy(Space.m),
        Alignment.CenterHorizontally
    ) {
        Badge(device.icon)
        Text(
            device.localizedName(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}
