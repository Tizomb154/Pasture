package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "repro_cycles",
    indices = [Index(value = ["animalId", "status", "isDeleted"])],
)
data class ReproCycleEntity(
    @PrimaryKey override val id: String,
    val animalId: String,
    val aiDate: Long,
    val strawCode: String,
    val status: ReproStatus,
    val checkDate: Long? = null,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
