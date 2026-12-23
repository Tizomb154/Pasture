package com.farm.cattlemanager.feature.settings

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farm.cattlemanager.core.preferences.PreferencesManager
import com.farm.cattlemanager.core.sync.SyncWorker
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.OneTimeWorkRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class SettingsState(
    val syncIntervalMinutes: Int = 15,
    val syncWifiOnly: Boolean = true,
    val lastSyncTimestamp: Long = 0L,
    val syncStatus: String = "idle",
    val isSyncing: Boolean = false,
    val syncError: String? = null,
    val appVersion: String = "0.1.0",
    val buildNumber: String = "1",
    val appLocale: String? = null,
)

class SettingsViewModel(
    private val preferencesManager: PreferencesManager,
    private val application: Application,
) : ViewModel() {

    private val _syncInterval = MutableStateFlow(15)
    private val _syncWifiOnly = MutableStateFlow(true)
    private val _lastSyncTimestamp = MutableStateFlow(0L)
    private val _syncStatus = MutableStateFlow("idle")
    private val _isSyncing = MutableStateFlow(false)
    private val _syncError = MutableStateFlow<String?>(null)
    private val _appLocale = MutableStateFlow<String?>(null)

    private val syncIntervalFlow: Flow<Int> = _syncInterval
    private val syncWifiOnlyFlow: Flow<Boolean> = _syncWifiOnly
    private val lastSyncTimestampFlow: Flow<Long> = _lastSyncTimestamp
    private val syncStatusFlow: Flow<String> = _syncStatus
    private val isSyncingFlow: Flow<Boolean> = _isSyncing
    private val syncErrorFlow: Flow<String?> = _syncError
    private val appLocaleFlow: Flow<String?> = _appLocale

    // Combine first 5 flows, then combine with the 6th, then with 7th
    private val combined5 = combine(
        syncIntervalFlow,
        syncWifiOnlyFlow,
        lastSyncTimestampFlow,
        syncStatusFlow,
        isSyncingFlow
    ) { interval, wifiOnly, lastSync, status, isSyncing ->
        SettingsTuple5(interval, wifiOnly, lastSync, status, isSyncing)
    }

    private val combined6 = combine(
        combined5,
        syncErrorFlow
    ) { tuple5, error ->
        SettingsTuple6(tuple5, error)
    }

    val settingsState = combine(
        combined6,
        appLocaleFlow
    ) { tuple6, locale ->
        SettingsState(
            syncIntervalMinutes = tuple6.tuple5.interval,
            syncWifiOnly = tuple6.tuple5.wifiOnly,
            lastSyncTimestamp = tuple6.tuple5.lastSync,
            syncStatus = tuple6.tuple5.status,
            isSyncing = tuple6.tuple5.isSyncing,
            syncError = tuple6.error,
            appLocale = locale,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        SettingsState()
    )

    private data class SettingsTuple5(
        val interval: Int,
        val wifiOnly: Boolean,
        val lastSync: Long,
        val status: String,
        val isSyncing: Boolean,
    )

    private data class SettingsTuple6(
        val tuple5: SettingsTuple5,
        val error: String?,
    )

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesManager.syncIntervalMinutes.collect { _syncInterval.value = it }
        }
        viewModelScope.launch {
            preferencesManager.syncWifiOnly.collect { _syncWifiOnly.value = it }
        }
        viewModelScope.launch {
            preferencesManager.lastSyncTimestamp.collect { _lastSyncTimestamp.value = it }
        }
        viewModelScope.launch {
            preferencesManager.syncStatus.collect { _syncStatus.value = it }
        }
        viewModelScope.launch {
            preferencesManager.appLocale.collect { _appLocale.value = it }
        }
    }

    fun updateSyncInterval(minutes: Int) {
        viewModelScope.launch {
            preferencesManager.setSyncIntervalMinutes(minutes)
            reschedulePeriodicSync()
        }
    }

    fun updateSyncWifiOnly(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setSyncWifiOnly(enabled)
            reschedulePeriodicSync()
        }
    }

    fun updateAppLocale(locale: String?) {
        viewModelScope.launch {
            preferencesManager.setAppLocale(application, locale)
        }
    }

    fun triggerManualSync() {
        _isSyncing.value = true
        _syncError.value = null
        _syncStatus.value = "syncing"

        viewModelScope.launch {
            try {
                val workManager = WorkManager.getInstance()
                workManager.enqueueUniqueWork(
                    "manual_sync",
                    ExistingWorkPolicy.REPLACE,
                    OneTimeWorkRequest.Builder(SyncWorker::class.java).build()
                )
                // For demo, we simulate success immediately
                // In real app, you'd observe the work result
                _syncStatus.value = "success"
                _isSyncing.value = false
                val now = System.currentTimeMillis()
                preferencesManager.setLastSyncTimestamp(now)
                preferencesManager.setSyncStatus("success")
            } catch (e: Exception) {
                _syncStatus.value = "failed"
                _isSyncing.value = false
                _syncError.value = e.message ?: "Error desconocido"
                preferencesManager.setSyncStatus("failed")
            }
        }
    }

    private fun reschedulePeriodicSync() {
        viewModelScope.launch {
            val workManager = WorkManager.getInstance()
            val constraints = if (_syncWifiOnly.value) {
                androidx.work.Constraints.Builder()
                    .setRequiredNetworkType(androidx.work.NetworkType.UNMETERED)
                    .build()
            } else {
                androidx.work.Constraints.Builder()
                    .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                    .build()
            }

            val syncRequest = PeriodicWorkRequest.Builder(
                SyncWorker::class.java,
                _syncInterval.value.toLong(),
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            workManager.enqueueUniquePeriodicWork(
                "periodic_sync",
                ExistingPeriodicWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }

    fun clearAllData() {
        // Implementation would clear Room database
        // For now, just log
    }
}