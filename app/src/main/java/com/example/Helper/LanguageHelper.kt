package com.example.AksApp.Helper

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LanguageHelper {

    fun setLocale(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)  // Optional: Set layout direction for RTL languages
        context.createConfigurationContext(config) // This will update the context configuration
        context.resources.updateConfiguration(config, context.resources.displayMetrics)

        // Save the language preference for future sessions
        val sharedPreferences = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("LANGUAGE_CODE", languageCode)
            apply()
        }
    }

    fun getSavedLanguage(context: Context): String {
        val sharedPreferences = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getString("LANGUAGE_CODE", "en") ?: "en"
    }
}