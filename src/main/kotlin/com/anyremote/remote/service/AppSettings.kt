package com.anyremote.remote.service

import android.app.UiModeManager
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.content.edit
import com.anyremote.remote.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Appearance(val key: String, @StringRes val label: Int) {
    SYSTEM("system", R.string.theme_system),
    LIGHT("light", R.string.theme_light),
    DARK("dark", R.string.theme_dark);

    fun isDark(phoneIsDark: Boolean) = when (this) {
        SYSTEM -> phoneIsDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun of(key: String?) = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class Settings(
    val appearance: Appearance = Appearance.SYSTEM,
    val dynamicColor: Boolean = false,
    val vibration: Boolean = true,
    val checkUpdates: Boolean = true,
    val irNoticeSeen: Boolean = false
)

/** What the person chose in Settings. It works at once and is saved at once. */
object AppSettings {
    /** Older versions used this file name too. A new name would lose people's remotes. */
    internal const val PREFS_NAME = "mi_favorites_prefs"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color"
    private const val KEY_VIBRATION = "vibration_enabled"
    private const val KEY_CHECK_UPDATES = "check_updates"
    private const val KEY_IR_NOTICE_SEEN = "ir_notice_dismissed"

    private val _state = MutableStateFlow(Settings())
    val state = _state.asStateFlow()

    fun init(context: Context) {
        _state.value = read(prefs(context))
        applyAppearance(context, _state.value.appearance)
    }

    fun change(context: Context, change: (Settings) -> Settings) {
        _state.update(change)
        val now = _state.value
        // why commit: a choice, or a restored backup, must survive the phone dying right after.
        prefs(context).edit(commit = true) {
            putString(KEY_THEME, now.appearance.key)
            putBoolean(KEY_DYNAMIC_COLOR, now.dynamicColor)
            putBoolean(KEY_VIBRATION, now.vibration)
            putBoolean(KEY_CHECK_UPDATES, now.checkUpdates)
            putBoolean(KEY_IR_NOTICE_SEEN, now.irNoticeSeen)
        }
        applyAppearance(context, now.appearance)
    }

    internal fun read(prefs: SharedPreferences): Settings {
        val defaults = Settings()
        return Settings(
            appearance = Appearance.of(prefs.safeString(KEY_THEME)),
            dynamicColor = prefs.safeBoolean(KEY_DYNAMIC_COLOR, defaults.dynamicColor),
            vibration = prefs.safeBoolean(KEY_VIBRATION, defaults.vibration),
            checkUpdates = prefs.safeBoolean(KEY_CHECK_UPDATES, defaults.checkUpdates),
            irNoticeSeen = prefs.safeBoolean(KEY_IR_NOTICE_SEEN, defaults.irNoticeSeen)
        )
    }

    /** Tells Android too, so the start screen has the same colors and does not flash white. */
    private fun applyAppearance(context: Context, appearance: Appearance) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        context
            .getSystemService(UiModeManager::class.java)
            ?.setApplicationNightMode(
                when (appearance) {
                    Appearance.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                    Appearance.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    Appearance.DARK -> UiModeManager.MODE_NIGHT_YES
                }
            )
    }

    internal fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}

/**
 * Saved values of the wrong type, from an old bug or a damaged file, read as absent.
 * The plain getters throw ClassCastException for those, which would crash every start.
 */
internal fun SharedPreferences.safeString(key: String): String? = all[key] as? String

internal fun SharedPreferences.safeBoolean(key: String, fallback: Boolean): Boolean =
    all[key] as? Boolean ?: fallback

internal fun SharedPreferences.safeInt(key: String, fallback: Int): Int = all[key] as? Int ?: fallback

internal fun SharedPreferences.safeStringSet(key: String): Set<String> =
    (all[key] as? Set<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
