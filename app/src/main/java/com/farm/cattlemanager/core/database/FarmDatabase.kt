package com.farm.cattlemanager.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.farm.cattlemanager.core.database.dao.AnimalDao
import com.farm.cattlemanager.core.database.dao.EventDao
import com.farm.cattlemanager.core.database.dao.IngredientDao
import com.farm.cattlemanager.core.database.dao.MilkLogDao
import com.farm.cattlemanager.core.database.dao.RecipeDao
import com.farm.cattlemanager.core.database.dao.ReproCycleDao
import com.farm.cattlemanager.core.database.dao.StockLedgerDao
import com.farm.cattlemanager.core.database.dao.SyncStateDao
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.FarmConverters
import com.farm.cattlemanager.core.database.entity.IngredientEntity
import com.farm.cattlemanager.core.database.entity.MemberEntity
import com.farm.cattlemanager.core.database.entity.MilkLogEntity
import com.farm.cattlemanager.core.database.entity.RecipeEntity
import com.farm.cattlemanager.core.database.entity.ReproCycleEntity
import com.farm.cattlemanager.core.database.entity.StockLedgerEntity
import com.farm.cattlemanager.core.database.entity.SyncStateEntity

@Database(
    entities = [
        MemberEntity::class,
        AnimalEntity::class,
        EventEntity::class,
        MilkLogEntity::class,
        ReproCycleEntity::class,
        IngredientEntity::class,
        StockLedgerEntity::class,
        RecipeEntity::class,
        SyncStateEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(FarmConverters::class)
abstract class FarmDatabase : RoomDatabase() {
    abstract fun animalDao(): AnimalDao
    abstract fun eventDao(): EventDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun milkLogDao(): MilkLogDao
    abstract fun recipeDao(): RecipeDao
    abstract fun reproCycleDao(): ReproCycleDao
    abstract fun stockLedgerDao(): StockLedgerDao
    abstract fun syncStateDao(): SyncStateDao

    companion object {
        @Volatile private var INSTANCE: FarmDatabase? = null

        fun getInstance(context: Context): FarmDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FarmDatabase::class.java,
                    "farm-db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
