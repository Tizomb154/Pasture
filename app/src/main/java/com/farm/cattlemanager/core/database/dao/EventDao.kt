package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.farm.cattlemanager.core.database.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg events: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: EventEntity)

    @Query("SELECT * FROM events WHERE animalId = :animalId AND isDeleted = 0 ORDER BY scheduledAt DESC LIMIT 20")
    fun observeRecentByAnimal(animalId: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE animalId = :animalId AND isDeleted = 0 AND completedAt IS NULL ORDER BY scheduledAt")
    fun observePendingByAnimal(animalId: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isDeleted = 0 AND completedAt IS NULL ORDER BY scheduledAt")
    fun observeAllPending(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isDeleted = 0 AND completedAt IS NULL AND scheduledAt < :now ORDER BY scheduledAt")
    fun observeOverdue(now: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isDeleted = 0 AND completedAt IS NULL AND scheduledAt >= :startOfDay AND scheduledAt < :endOfDay ORDER BY scheduledAt")
    fun observeToday(startOfDay: Long, endOfDay: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isDeleted = 0 AND completedAt IS NULL AND scheduledAt >= :startOfDay ORDER BY scheduledAt")
    fun observeUpcoming(startOfDay: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isDeleted = 0 AND completedAt IS NULL AND scheduledAt > :now ORDER BY scheduledAt")
    fun getAllPendingForReschedule(now: Long): List<EventEntity>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): EventEntity?

    @Query("SELECT * FROM events WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<EventEntity>

    @Query("SELECT * FROM events WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<EventEntity>

    @Query("UPDATE events SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}