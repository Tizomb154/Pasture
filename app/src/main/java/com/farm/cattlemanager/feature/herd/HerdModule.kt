package com.farm.cattlemanager.feature.herd

import com.farm.cattlemanager.core.database.FarmDatabase
import com.farm.cattlemanager.core.database.dao.AnimalDao
import com.farm.cattlemanager.core.database.dao.EventDao
import com.farm.cattlemanager.core.database.dao.MilkLogDao
import com.farm.cattlemanager.core.database.dao.ReproCycleDao
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val herdModule = module {
    single { HerdRepository(get()) }
    single { AnimalDetailViewModel(
        animalRepository = get(),
        eventDao = get(),
        milkLogDao = get(),
        reproCycleDao = get(),
    ) }
    single { HerdViewModel(get()) }
}

val databaseModule = module {
    single { FarmDatabase.getInstance(androidContext()) }
    single<AnimalDao> { get<FarmDatabase>().animalDao() }
    single<EventDao> { get<FarmDatabase>().eventDao() }
    single<MilkLogDao> { get<FarmDatabase>().milkLogDao() }
    single<ReproCycleDao> { get<FarmDatabase>().reproCycleDao() }
}