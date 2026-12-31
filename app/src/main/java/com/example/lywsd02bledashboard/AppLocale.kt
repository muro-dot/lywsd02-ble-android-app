package com.example.lywsd02bledashboard

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import java.util.Locale

/**
 * Applies the in-app language to a context.
 * The application context otherwise keeps the phone language, so strings loaded
 * outside the activity would ignore the language selected in the app.
 */
object AppLocale {
    private const val PREFS_NAME = "lywsd02_preferences"
    private const val KEY_APP_LANGUAGE = "app_language"

    fun localizedContext(context: Context): Context {
        val savedLang = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_APP_LANGUAGE, "system") ?: "system"
        val targetLocale = localeFor(savedLang)
        if (targetLocale == null) {
            Locale.setDefault(systemLocale())
            return context
        }

        Locale.setDefault(targetLocale)
        val config = Configuration(context.resources.configuration)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(targetLocale)
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            config.locale = targetLocale
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            context
        }
    }

    private fun localeFor(savedLang: String): Locale? = when (savedLang) {
        "ko" -> Locale.KOREAN
        "en" -> Locale.ENGLISH
        else -> null
    }

    private fun systemLocale(): Locale {
        val configuration = Resources.getSystem().configuration
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            configuration.locale
        }
    }
}
