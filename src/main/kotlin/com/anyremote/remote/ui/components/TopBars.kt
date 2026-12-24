package com.anyremote.remote.ui.components

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.anyremote.remote.R
import com.anyremote.remote.ui.theme.TextSize

/** One line. A long name gets smaller before it is cut. */
@Composable
internal fun BarTitle(text: String) = Text(
    text,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    autoSize = TextAutoSize.StepBased(TextSize.min, MaterialTheme.typography.titleLarge.fontSize)
)

/** A small screen's top bar: its title, and the arrow back that turns around in Hebrew and Arabic. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(title: String, onBack: () -> Unit) = TopAppBar(
    title = { BarTitle(title) },
    navigationIcon = { BackButton(onBack) }
)

@Composable
fun BackButton(onBack: () -> Unit) = IconButton(onClick = onBack) {
    Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
}
