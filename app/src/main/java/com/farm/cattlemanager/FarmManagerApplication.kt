package com.farm.cattlemanager

import android.app.Application
import android.content.res.Configuration
import android.os.LocaleList
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import com.farm.cattlemanager.core.preferences.preferencesModule
import com.farm.cattlemanager.feature.calendar.calendarModule
import com.farm.cattlemanager.feature.feed.feedDatabaseModule
import com.farm.cattlemanager.feature.feed.feedModule
import com.farm.cattlemanager.feature.herd.databaseModule
import com.farm.cattlemanager.feature.herd.herdModule
import com.farm.cattlemanager.feature.settings.settingsModule

private val LOCALE_KEY = stringPreferencesKey("app_locale")
val Application.dataStore by preferencesDataStore(name = "farm_preferences")

class FarmManagerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        applySavedLocale()
        startKoin {
            androidContext(this@FarmManagerApplication)
            modules(
                databaseModule,
                herdModule,
                calendarModule,
                feedModule,
                feedDatabaseModule,
                preferencesModule,
                settingsModule,
            )
        }
    }

    private fun applySavedLocale() {
        val locale = runBlocking {
            dataStore.data
                .map { it[LOCALE_KEY] }
                .first() as String?
        }
        locale?.let { setAppLocale(this, it) }
    }

    override fun attachBaseContext(base: android.content.Context) {
        val locale = runBlocking {
            dataStore.data
                .map { it[LOCALE_KEY] }
                .first() as String?
        }
        val updatedBase = locale?.let { setAppLocale(base, it) } ?: base
        super.attachBaseContext(updatedBase)
    }

    private fun setAppLocale(context: android.content.Context, localeCode: String): android.content.Context {
        val locale = if (localeCode.isBlank()) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(localeCode)
        }
        val configuration = context.resources.configuration
        configuration.setLocales(locale)
        return context.createConfigurationContext(configuration)
    }
}