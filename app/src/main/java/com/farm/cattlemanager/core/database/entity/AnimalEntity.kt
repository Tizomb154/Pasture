package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "animals",
    indices = [Index(value = ["isDeleted", "earTag", "nickname"])],
)
data class AnimalEntity(
    @PrimaryKey override val id: String,
    val earTag: String,
    val nickname: String = "",
    val category: String = "",
    val lot: String = "",
    val status: String = "ACTIVE",
    val photoDriveId: String? = null,
    val photoUpdatedAt: Long? = null,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
