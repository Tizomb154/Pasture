package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg animals: AnimalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(animal: AnimalEntity)

    @Query("SELECT * FROM animals WHERE isDeleted = 0 ORDER BY earTag")
    fun observeActive(): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE isDeleted = 0 AND (earTag LIKE '%' || :query || '%' OR nickname LIKE '%' || :query || '%') ORDER BY earTag")
    suspend fun searchActive(query: String): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE isDeleted = 0 AND (earTag LIKE '%' || :query || '%' OR nickname LIKE '%' || :query || '%') ORDER BY earTag")
    fun searchActiveFlow(query: String): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AnimalEntity?

    @Query("SELECT * FROM animals WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<AnimalEntity>

    @Query("UPDATE animals SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}
