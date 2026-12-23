package com.farm.cattlemanager.feature.settings

import android.app.Application
import com.farm.cattlemanager.core.preferences.PreferencesManager
import com.farm.cattlemanager.core.sync.DefaultSyncRepository
import com.farm.cattlemanager.core.sync.SyncRepository
import com.farm.cattlemanager.core.database.FarmDatabase
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val settingsModule = module {
    single<SyncRepository> { DefaultSyncRepository(get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get<Application>()) }
}