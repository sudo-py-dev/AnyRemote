package com.anyremote.remote.ui

/** The phones, languages and text sizes that every screen is drawn in. */
enum class Look(val phone: String, val dark: Boolean = false, val text: Float = 1f) {
    LIGHT("en-w411dp-h891dp-xhdpi"),
    SMALL_BIG_TEXT("iw-ldrtl-w320dp-h568dp-xhdpi", dark = true, text = 2f),
    DARK("en-w411dp-h891dp-xhdpi", dark = true),
    HEBREW("iw-ldrtl-w411dp-h891dp-xhdpi"),
    SMALL("en-w320dp-h568dp-xhdpi"),
    SIDEWAYS("en-w891dp-h411dp-land-xhdpi"),
    TABLET("en-w800dp-h1280dp-hdpi"),
    BIG_TEXT("en-w411dp-h891dp-xhdpi", text = 2f)
}
