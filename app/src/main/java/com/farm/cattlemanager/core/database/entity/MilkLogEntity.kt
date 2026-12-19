package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "milk_logs",
    indices = [Index(value = ["animalId", "date", "shift", "isDeleted"])],
)
data class MilkLogEntity(
    @PrimaryKey override val id: String,
    val animalId: String? = null,
    val lot: String? = null,
    val date: Long,
    val shift: Shift,
    val liters: Double,
    val withdrawalFlag: Boolean = false,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
