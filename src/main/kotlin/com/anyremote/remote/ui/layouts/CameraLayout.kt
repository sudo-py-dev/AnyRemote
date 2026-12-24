package com.anyremote.remote.ui.layouts

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.ui.components.ChipChoice
import com.anyremote.remote.ui.components.RemoteButton
import com.anyremote.remote.ui.components.RemoteSection
import com.anyremote.remote.ui.theme.KeySize
import com.anyremote.remote.ui.theme.Size
import java.util.Locale

/** "2 sec" in the app's language. The section already says that it is a delay. */
private fun seconds(locale: Locale, value: Int): String = MeasureFormat
    .getInstance(locale, MeasureFormat.FormatWidth.SHORT)
    .format(Measure(value, MeasureUnit.SECOND))

@Composable
fun CameraLayout(onKey: (RemoteKey) -> Unit) {
    val shutter = rememberSaveable { mutableStateOf(RemoteKey.SHUTTER) }
    val locale = LocalConfiguration.current.locales[0]
    val delays =
        listOf(
            RemoteKey.SHUTTER to stringResource(R.string.camera_delay_instant),
            RemoteKey.SHUTTER_2S to seconds(locale, 2),
            RemoteKey.SHUTTER_5S to seconds(locale, 5),
            RemoteKey.SHUTTER_10S to seconds(locale, 10)
        )
    val scheme = MaterialTheme.colorScheme

    RemoteParts({
        Text(
            stringResource(R.string.camera_dslr_shutter),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium
        )
        RemoteButton(
            { onKey(shutter.value) },
            Modifier.size(KeySize.shutter),
            container = scheme.primaryContainer,
            contentColor = scheme.onPrimary
        ) {
            Box(Modifier.size(KeySize.shutterDisc).background(scheme.primary, CircleShape), Alignment.Center) {
                Icon(
                    painterResource(R.drawable.ic_photo_camera),
                    stringResource(R.string.cd_shutter),
                    Modifier.size(Size.iconHero)
                )
            }
        }
    }) {
        RemoteSection(stringResource(R.string.delay)) {
            ChipChoice(delays, shutter.value) { shutter.value = it }
        }
    }
}
