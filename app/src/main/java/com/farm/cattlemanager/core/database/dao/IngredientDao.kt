package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.farm.cattlemanager.core.database.entity.IngredientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg ingredients: IngredientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ingredient: IngredientEntity)

    @Update
    suspend fun updateAll(vararg ingredients: IngredientEntity)

    @Query("SELECT * FROM ingredients WHERE isDeleted = 0 ORDER BY name")
    fun observeAllActive(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE id = :id AND isDeleted = 0")
    fun observeById(id: String): Flow<IngredientEntity?>

    @Query("SELECT * FROM ingredients WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): IngredientEntity?

    @Query("SELECT * FROM ingredients WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<IngredientEntity>

    @Query("SELECT * FROM ingredients WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<IngredientEntity>

    @Query("UPDATE ingredients SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}