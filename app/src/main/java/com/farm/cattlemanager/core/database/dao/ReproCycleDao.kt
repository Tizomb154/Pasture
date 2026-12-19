package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.farm.cattlemanager.core.database.entity.ReproCycleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReproCycleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg cycles: ReproCycleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cycle: ReproCycleEntity)

    @Query("SELECT * FROM repro_cycles WHERE animalId = :animalId AND isDeleted = 0 ORDER BY aiDate DESC LIMIT 1")
    fun observeLatestByAnimal(animalId: String): Flow<ReproCycleEntity?>

    @Query("SELECT * FROM repro_cycles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ReproCycleEntity?

    @Query("SELECT * FROM repro_cycles WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<ReproCycleEntity>

    @Query("SELECT * FROM repro_cycles WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<ReproCycleEntity>

    @Query("UPDATE repro_cycles SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}