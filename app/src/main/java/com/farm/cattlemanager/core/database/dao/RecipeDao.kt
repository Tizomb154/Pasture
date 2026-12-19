package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.farm.cattlemanager.core.database.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg recipes: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: RecipeEntity)

    @Update
    suspend fun updateAll(vararg recipes: RecipeEntity)

    @Query("SELECT * FROM recipes WHERE isDeleted = 0 ORDER BY name")
    fun observeAllActive(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id AND isDeleted = 0")
    fun observeById(id: String): Flow<RecipeEntity?>

    @Query("SELECT * FROM recipes WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): RecipeEntity?

    @Query("SELECT * FROM recipes WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<RecipeEntity>

    @Query("SELECT * FROM recipes WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<RecipeEntity>

    @Query("UPDATE recipes SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}