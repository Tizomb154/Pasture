package com.farm.cattlemanager.feature.calendar

import com.farm.cattlemanager.feature.today.TodayViewModel
import org.koin.dsl.module

val calendarModule = module {
    single { CalendarViewModel(eventDao = get()) }
    single { TodayViewModel(eventDao = get()) }
}