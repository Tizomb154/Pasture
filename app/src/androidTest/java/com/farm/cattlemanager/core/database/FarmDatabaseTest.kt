package com.farm.cattlemanager.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import com.farm.cattlemanager.core.database.entity.StockLedgerEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FarmDatabaseTest {
    private lateinit var database: FarmDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            FarmDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun activeAnimalSearch_excludesSoftDeletedRows() = runBlocking {
        database.animalDao().insertAll(
            AnimalEntity(id = "active", earTag = "A-001", nickname = "Luna"),
            AnimalEntity(id = "deleted", earTag = "A-002", nickname = "Luna", isDeleted = true),
        )

        val result = database.animalDao().searchActive("Luna")

        assertEquals(listOf("active"), result.map { it.id })
        assertEquals(1, database.animalDao().observeActive().first().size)
    }

    @Test
    fun stockBalance_sumsAppendOnlyDeltas() = runBlocking {
        database.stockLedgerDao().insertAll(
            StockLedgerEntity(id = "in", ingredientId = "hay", delta = 10.0, reason = "delivery"),
            StockLedgerEntity(id = "out", ingredientId = "hay", delta = -3.5, reason = "feeding"),
            StockLedgerEntity(id = "other", ingredientId = "salt", delta = 2.0, reason = "delivery"),
        )

        assertEquals(6.5, database.stockLedgerDao().balanceFor("hay"), 0.0)
    }

    @Test
    fun syncState_storesWatermark() = runBlocking {
        database.syncStateDao().setLastSyncAt(1234L)

        assertEquals(1234L, database.syncStateDao().lastSyncAt())
        assertTrue(database.openHelper.readableDatabase.isOpen)
    }
}
