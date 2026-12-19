package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.farm.cattlemanager.core.database.entity.SyncStateEntity

@Dao
interface SyncStateDao {
    @Query("SELECT * FROM sync_state WHERE id = 'state' LIMIT 1")
    suspend fun state(): SyncStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(value: SyncStateEntity)

    @Query("SELECT lastSyncAt FROM sync_state WHERE id = 'state' LIMIT 1")
    suspend fun lastSyncAt(): Long?

    suspend fun setLastSyncAt(value: Long) {
        upsert((state() ?: SyncStateEntity()).copy(lastSyncAt = value))
    }
}
