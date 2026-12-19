package com.farm.cattlemanager.feature.feed

import com.farm.cattlemanager.core.database.FarmDatabase
import com.farm.cattlemanager.core.database.dao.IngredientDao
import com.farm.cattlemanager.core.database.dao.MilkLogDao
import com.farm.cattlemanager.core.database.dao.RecipeDao
import com.farm.cattlemanager.core.database.dao.StockLedgerDao
import org.koin.dsl.module

val feedModule = module {
    single { FeedRepository(
        ingredientDao = get(),
        recipeDao = get(),
        stockLedgerDao = get(),
    ) }
    single { FeedViewModel(
        feedRepository = get(),
        eventDao = get(),
        milkLogDao = get(),
    ) }
}

val feedDatabaseModule = module {
    single<IngredientDao> { get<FarmDatabase>().ingredientDao() }
    single<RecipeDao> { get<FarmDatabase>().recipeDao() }
    single<StockLedgerDao> { get<FarmDatabase>().stockLedgerDao() }
}