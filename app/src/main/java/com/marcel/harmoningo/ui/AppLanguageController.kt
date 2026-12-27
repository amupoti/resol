package com.marcel.harmoningo.ui

import android.content.Context
import android.content.res.Configuration
import com.marcel.harmoningo.data.SettingsRepository
import com.marcel.harmoningo.model.AppLanguage
import java.util.Locale

/** Applies the language chosen in the app, independently of the device language. */
object AppLanguageController {
    fun wrap(base: Context): Context = wrap(base, SettingsRepository(base).language())

    fun wrap(base: Context, language: AppLanguage): Context {
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(language.tag))
        return base.createConfigurationContext(configuration)
    }
}
