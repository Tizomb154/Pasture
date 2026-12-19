package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey override val id: String,
    val name: String,
    val itemsJson: String,
    val totalCost: Double,
    val targetLotOrAnimal: String? = null,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
