package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_ledger",
    indices = [Index(value = ["ingredientId", "updatedAt", "isDeleted"])],
)
data class StockLedgerEntity(
    @PrimaryKey override val id: String,
    val ingredientId: String,
    val delta: Double,
    val reason: String,
    val refId: String? = null,
    override val updatedAt: Long = System.currentTimeMillis(),
    override val updatedBy: String = "",
    override val isDeleted: Boolean = false,
) : SyncableEntity
