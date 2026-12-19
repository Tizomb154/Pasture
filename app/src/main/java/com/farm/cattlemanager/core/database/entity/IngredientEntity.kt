package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey override val id: String,
    val name: String,
    val unit: String,
    val unitCost: Double,
    val cachedStock: Double = 0.0,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
