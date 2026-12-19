package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "events",
    indices = [Index(value = ["animalId", "scheduledAt", "isDeleted"])],
)
data class EventEntity(
    @PrimaryKey override val id: String,
    val animalId: String,
    val type: EventType,
    val scheduledAt: Long,
    val completedAt: Long? = null,
    val notes: String? = null,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
