package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val id: String = "state",
    val lastSyncAt: Long = 0L,
    val lastBackupWeek: String? = null,
    val lastBackupAt: Long? = null,
    val lastPurgeAt: Long? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedBy: String = "",
    val isDeleted: Boolean = false,
)
