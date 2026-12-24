package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.anyremote.remote.ui.theme.Motion
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space
import kotlinx.coroutines.delay

/** Says what is here, or what went wrong, with the one button that helps. */
@Composable
fun Message(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    action: @Composable () -> Unit = {}
) = Column(
    modifier.fillMaxWidth().padding(horizontal = Space.xl, vertical = Space.xxl),
    horizontalAlignment = Alignment.CenterHorizontally
) {
    Icon(painterResource(icon), contentDescription = null, Modifier.size(Size.iconHero), tint)
    Spacer(Modifier.height(Space.l))
    Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    if (detail != null) {
        Spacer(Modifier.height(Space.s))
        Text(
            detail,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
    Spacer(Modifier.height(Space.xl))
    action()
}

/** Waits a moment first, so quick loading does not blink. */
@Composable
fun LateLoading(modifier: Modifier = Modifier) {
    val show by
        produceState(false) {
            delay(Motion.LOADING_DELAY_MS)
            value = true
        }
    if (show) CircularProgressIndicator(modifier)
}
