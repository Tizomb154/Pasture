package com.farm.cattlemanager

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Handler
import android.os.LocaleList
import android.os.Looper
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import com.farm.cattlemanager.core.preferences.preferencesModule
import com.farm.cattlemanager.feature.calendar.calendarModule
import com.farm.cattlemanager.feature.feed.feedDatabaseModule
import com.farm.cattlemanager.feature.feed.feedModule
import com.farm.cattlemanager.feature.herd.databaseModule
import com.farm.cattlemanager.feature.herd.herdModule
import com.farm.cattlemanager.feature.settings.settingsModule

private const val LOCALE_KEY = "app_locale"
private const val PREFS_NAME = "farm_preferences"
val Application.dataStore by preferencesDataStore(name = PREFS_NAME)

class FarmManagerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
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
        // Apply saved locale after Koin is initialized
        applySavedLocaleAsync()
    }

    private fun applySavedLocaleAsync() {
        CoroutineScope(Dispatchers.IO).launch {
            // Read from SharedPreferences for simplicity (already synced with DataStore)
            val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val localeCode = prefs.getString(LOCALE_KEY, "") ?: ""
            if (localeCode.isNotBlank()) {
                Handler(Looper.getMainLooper()).post { applyLocale(this@FarmManagerApplication, localeCode) }
            }
        }
    }

    override fun attachBaseContext(base: Context) {
        // Read locale synchronously from SharedPreferences for early application
        val prefs = base.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val localeCode = prefs.getString(LOCALE_KEY, "") ?: ""
        if (localeCode.isNotBlank()) {
            val updatedBase = applyLocale(base, localeCode)
            super.attachBaseContext(updatedBase)
        } else {
            super.attachBaseContext(base)
        }
    }

    private fun applyLocale(context: Context, localeCode: String): Context {
        val locale = LocaleList.forLanguageTags(localeCode)
        val configuration = context.resources.configuration
        configuration.setLocales(locale)
        return context.createConfigurationContext(configuration)
    }
}