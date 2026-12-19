package com.farm.cattlemanager

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import com.farm.cattlemanager.core.preferences.preferencesModule
import com.farm.cattlemanager.feature.calendar.calendarModule
import com.farm.cattlemanager.feature.feed.feedDatabaseModule
import com.farm.cattlemanager.feature.feed.feedModule
import com.farm.cattlemanager.feature.herd.databaseModule
import com.farm.cattlemanager.feature.herd.herdModule
import com.farm.cattlemanager.feature.settings.settingsModule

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
    }
}