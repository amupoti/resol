package com.amupoti.resol.ui

import android.content.Context
import android.content.res.Configuration
import com.amupoti.resol.data.SettingsRepository
import com.amupoti.resol.model.AppLanguage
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
