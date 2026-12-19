package com.farm.cattlemanager.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.farm.cattlemanager.core.database.entity.StockLedgerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockLedgerDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(vararg entries: StockLedgerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: StockLedgerEntity)

    @Query("SELECT COALESCE(SUM(delta), 0.0) FROM stock_ledger WHERE ingredientId = :ingredientId AND isDeleted = 0")
    suspend fun balanceFor(ingredientId: String): Double

    @Query("SELECT COALESCE(SUM(delta), 0.0) as balance FROM stock_ledger WHERE ingredientId = :ingredientId AND isDeleted = 0")
    fun observeBalanceFor(ingredientId: String): Flow<StockBalance>

    @Query("SELECT * FROM stock_ledger WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StockLedgerEntity?

    @Query("SELECT * FROM stock_ledger WHERE (updatedAt > :lastSyncAt OR isDeleted = 1)")
    suspend fun getPendingSync(lastSyncAt: Long): List<StockLedgerEntity>

    @Query("SELECT * FROM stock_ledger WHERE isDeleted = 1 AND updatedAt < :cutoff")
    suspend fun getEligibleForPurge(cutoff: Long): List<StockLedgerEntity>

    @Query("UPDATE stock_ledger SET isDeleted = 1 WHERE id IN (:ids)")
    suspend fun softDeleteByIds(ids: List<String>)
}

data class StockBalance(val balance: Double)