package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.farm.cattlemanager.core.database.entity.MilkLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg logs: MilkLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: MilkLogEntity)

    @Query("SELECT * FROM milk_logs WHERE animalId = :animalId AND isDeleted = 0 ORDER BY date DESC, shift DESC LIMIT 14")
    fun observeRecentByAnimal(animalId: String): Flow<List<MilkLogEntity>>

    @Query("SELECT SUM(liters) FROM milk_logs WHERE animalId = :animalId AND isDeleted = 0 AND date >= :since")
    suspend fun sumLitersSince(animalId: String, since: Long): Double?

    @Query("SELECT * FROM milk_logs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MilkLogEntity?

    @Query("SELECT * FROM milk_logs WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<MilkLogEntity>

    @Query("SELECT * FROM milk_logs WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<MilkLogEntity>

    @Query("UPDATE milk_logs SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}