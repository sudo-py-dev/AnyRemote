package com.anyremote.remote.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Every size, duration and color of the app. Screens read these or MaterialTheme, never raw values.
 */

object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object Corner {
    val small = 8.dp
    val control = 12.dp
    val card = 20.dp
    val sheet = 28.dp
}

object Size {
    val touchMin = 48.dp
    val rowMin = 56.dp
    val icon = 24.dp
    val iconLarge = 32.dp
    val iconHero = 48.dp
    val badge = 48.dp
    val badgeLarge = 64.dp
    val badgeHero = 112.dp
    val tileMin = 152.dp

    val contentMax = 640.dp
    val twoPanes = 840.dp

    /** A phone held sideways is lower than this. */
    val lowWindow = 480.dp

    /** Leaves room for the round button under the last row. */
    val underButton = 96.dp
}

/** The keys of a remote. They are bigger than normal buttons, because people press without looking. */
object KeySize {
    val normal = 56.dp
    val large = 72.dp
    val power = 80.dp
    val shutter = 176.dp
    val shutterDisc = 128.dp
    val dpad = 248.dp
    val rockerHeight = 160.dp
    val option = 56.dp
    val padHeight = 272.dp
    val remoteMax = 440.dp
    val dial = 152.dp
    val dialSmall = 128.dp
    val dialStroke = 8.dp
}

object TextSize {
    /** The smallest a long label may shrink to before it is cut. */
    val min = 12.sp
}

object Motion {
    const val SMALL_MS = 180
    const val SCREEN_MS = 280

    /** Hold a key this long before it repeats, then once in each interval. */
    const val REPEAT_DELAY_MS = 400L
    const val REPEAT_INTERVAL_MS = 110L

    /** Quick loading shows nothing, so the screen does not blink. */
    const val LOADING_DELAY_MS = 300L
    const val PRESSED_SCALE = 0.95f
}

object Fade {
    /** A key that is off stays readable: 0.6 gives about 4:1, Material's 0.38 only 2.3:1. */
    const val DISABLED_CONTENT = 0.6f
    const val DISABLED_CONTAINER = 0.08f
}

internal val LightColors: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF0B57D0),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD3E3FD),
        onPrimaryContainer = Color(0xFF041E49),
        inversePrimary = Color(0xFFA8C7FA),
        secondary = Color(0xFF00639B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFC2E7FF),
        onSecondaryContainer = Color(0xFF001D35),
        tertiary = Color(0xFF146C2E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC4EED0),
        onTertiaryContainer = Color(0xFF072711),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        background = Color(0xFFF8FAFD),
        onBackground = Color(0xFF1F1F1F),
        surface = Color(0xFFF8FAFD),
        onSurface = Color(0xFF1F1F1F),
        surfaceVariant = Color(0xFFE1E3E1),
        onSurfaceVariant = Color(0xFF444746),
        surfaceTint = Color(0xFF0B57D0),
        inverseSurface = Color(0xFF303030),
        inverseOnSurface = Color(0xFFF2F2F2),
        outline = Color(0xFF747775),
        outlineVariant = Color(0xFFC4C7C5),
        surfaceBright = Color(0xFFF8FAFD),
        surfaceDim = Color(0xFFD3DBE5),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F6FB),
        surfaceContainer = Color(0xFFEDF1F8),
        surfaceContainerHigh = Color(0xFFE7EBF3),
        surfaceContainerHighest = Color(0xFFDFE4EC)
    )

internal val DarkColors: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFA8C7FA),
        onPrimary = Color(0xFF062E6F),
        primaryContainer = Color(0xFF0842A0),
        onPrimaryContainer = Color(0xFFD3E3FD),
        inversePrimary = Color(0xFF0B57D0),
        secondary = Color(0xFF7FCFFF),
        onSecondary = Color(0xFF003355),
        secondaryContainer = Color(0xFF004A77),
        onSecondaryContainer = Color(0xFFC2E7FF),
        tertiary = Color(0xFF6DD58C),
        onTertiary = Color(0xFF0A3818),
        tertiaryContainer = Color(0xFF0F5223),
        onTertiaryContainer = Color(0xFFC4EED0),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        background = Color(0xFF131314),
        onBackground = Color(0xFFE3E3E3),
        surface = Color(0xFF131314),
        onSurface = Color(0xFFE3E3E3),
        surfaceVariant = Color(0xFF444746),
        onSurfaceVariant = Color(0xFFC4C7C5),
        surfaceTint = Color(0xFFA8C7FA),
        inverseSurface = Color(0xFFE3E3E3),
        inverseOnSurface = Color(0xFF303030),
        outline = Color(0xFF8E918F),
        outlineVariant = Color(0xFF444746),
        surfaceBright = Color(0xFF37393B),
        surfaceDim = Color(0xFF131314),
        surfaceContainerLowest = Color(0xFF0E0E0F),
        surfaceContainerLow = Color(0xFF1B1C1D),
        surfaceContainer = Color(0xFF1F2022),
        surfaceContainerHigh = Color(0xFF292A2C),
        surfaceContainerHighest = Color(0xFF343537)
    )
