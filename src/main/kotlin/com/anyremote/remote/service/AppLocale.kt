package com.anyremote.remote.service

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import com.anyremote.remote.BuildConfig
import java.util.Locale

/**
 * The app's language. From Android 13 the phone keeps it, so it is also in the phone's settings.
 * Before that it is saved here, and [wrap] applies it.
 */
object AppLocale {
    private const val KEY_LANGUAGE = "selected_language"
    private const val SAME_AS_PHONE = "system"

    /** The list is written once, in build.gradle.kts. */
    val languages: List<String> = BuildConfig.LANGUAGES.split(",")

    /** Each language in its own words: English, עברית, Français. */
    fun nameOf(language: String): String {
        val locale = Locale.forLanguageTag(language)
        return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
    }

    /** Null means the same as the phone. */
    fun chosen(context: Context): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return saved(context)
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        return if (locales.isEmpty) null else languages.firstOrNull { isSame(it, locales[0]) }
    }

    fun choose(context: Context, language: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                if (language == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(language)
        } else {
            AppSettings.prefs(context).edit { putString(KEY_LANGUAGE, language ?: SAME_AS_PHONE) }
            (context as? Activity)?.recreate()
        }
    }

    /** People who chose a language in version 0.0.8 or older keep it on Android 13 and newer. */
    fun moveOldChoice(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val old = saved(context) ?: return
        AppSettings.prefs(context).edit { remove(KEY_LANGUAGE) }
        choose(context, old)
    }

    /** Text outside a screen, such as in a widget, needs the chosen language too. */
    fun wrap(context: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return context
        val locale = Locale.forLanguageTag(saved(context) ?: return context)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    private fun saved(context: Context): String? =
        AppSettings.prefs(context).getString(KEY_LANGUAGE, null)?.takeIf { it in languages }

    /** Hebrew is "iw" on some Android versions and "he" on others. */
    private fun isSame(language: String, locale: Locale) =
        Locale.forLanguageTag(language).language == Locale.forLanguageTag(locale.toLanguageTag()).language
}
