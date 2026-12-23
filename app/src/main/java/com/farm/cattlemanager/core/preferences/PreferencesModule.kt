package com.farm.cattlemanager.core.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import org.koin.dsl.module

private val SYNC_INTERVAL_KEY = intPreferencesKey("sync_interval_minutes")
private val SYNC_WIFI_ONLY_KEY = booleanPreferencesKey("sync_wifi_only")
private val LAST_SYNC_TIMESTAMP_KEY = longPreferencesKey("last_sync_timestamp")
private val SYNC_STATUS_KEY = stringPreferencesKey("sync_status")
private val FARM_ID_KEY = stringPreferencesKey("farm_id")
private val LOCALE_KEY = stringPreferencesKey("app_locale")
private const val LOCALE_KEY_STR = "app_locale"
private const val PREFS_NAME = "farm_preferences"

// Property delegate extension for DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREFS_NAME)

val preferencesModule = module {
    single { PreferencesManager(get()) }
    single { createDataStore(get()) }
}

fun createDataStore(context: Context): DataStore<Preferences> = context.dataStore

class PreferencesManager(private val dataStore: DataStore<Preferences>) {

    val syncIntervalMinutes: Flow<Int> = dataStore.data
        .map { preferences -> preferences[SYNC_INTERVAL_KEY] ?: 15 }
        .distinctUntilChanged()

    val syncWifiOnly: Flow<Boolean> = dataStore.data
        .map { preferences -> preferences[SYNC_WIFI_ONLY_KEY] ?: true }
        .distinctUntilChanged()

    val lastSyncTimestamp: Flow<Long> = dataStore.data
        .map { preferences -> preferences[LAST_SYNC_TIMESTAMP_KEY] ?: 0L }
        .distinctUntilChanged()

    val syncStatus: Flow<String> = dataStore.data
        .map { preferences -> preferences[SYNC_STATUS_KEY] ?: "idle" }
        .distinctUntilChanged()

    val farmId: Flow<String?> = dataStore.data
        .map { preferences -> preferences[FARM_ID_KEY] }
        .distinctUntilChanged()

    val appLocale: Flow<String?> = dataStore.data
        .map { preferences -> preferences[LOCALE_KEY] }
        .distinctUntilChanged()

    suspend fun setSyncIntervalMinutes(minutes: Int) {
        dataStore.edit { it[SYNC_INTERVAL_KEY] = minutes }
    }

    suspend fun setSyncWifiOnly(enabled: Boolean) {
        dataStore.edit { it[SYNC_WIFI_ONLY_KEY] = enabled }
    }

    suspend fun setLastSyncTimestamp(timestamp: Long) {
        dataStore.edit { it[LAST_SYNC_TIMESTAMP_KEY] = timestamp }
    }

    suspend fun setSyncStatus(status: String) {
        dataStore.edit { it[SYNC_STATUS_KEY] = status }
    }

    suspend fun setFarmId(farmId: String) {
        dataStore.edit { it[FARM_ID_KEY] = farmId }
    }

    suspend fun setAppLocale(context: Context, locale: String?) {
        dataStore.edit { preferences ->
            if (locale == null || locale.isBlank()) {
                preferences.remove(LOCALE_KEY)
            } else {
                preferences[LOCALE_KEY] = locale
            }
        }
        // Also write to SharedPreferences for synchronous read in attachBaseContext
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        if (locale == null || locale.isBlank()) {
            editor.remove(LOCALE_KEY_STR)
        } else {
            editor.putString(LOCALE_KEY_STR, locale)
        }
        editor.apply()
    }

    // Blocking function for Worker context
    fun getFarmIdBlocking(): String? = runBlocking { farmId.firstOrNull() }

    // Blocking function for Worker context
    fun getLastSyncTimestampBlocking(): Long = runBlocking { lastSyncTimestamp.firstOrNull() ?: 0L }
}