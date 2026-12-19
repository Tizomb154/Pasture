package com.farm.cattlemanager.feature.herd

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.farm.cattlemanager.core.database.FarmDatabase
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HerdRepositoryTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: FarmDatabase
    private lateinit var repository: HerdRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            FarmDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = HerdRepository(database.animalDao())
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun searchActive_returnsAllActiveWhenQueryEmpty() = runBlocking {
        database.animalDao().insertAll(
            AnimalEntity(id = "1", earTag = "A-001", nickname = "Luna"),
            AnimalEntity(id = "2", earTag = "A-002", nickname = "Sol"),
            AnimalEntity(id = "3", earTag = "A-003", nickname = "Nina", isDeleted = true),
        )

        val results = repository.searchActive("")

        assertEquals(2, results.size)
        assertFalse(results.any { it.isDeleted })
    }

    @Test
    fun searchActive_filtersByEarTagAndNickname() = runBlocking {
        database.animalDao().insertAll(
            AnimalEntity(id = "1", earTag = "A-001", nickname = "Luna"),
            AnimalEntity(id = "2", earTag = "B-001", nickname = "Sol"),
            AnimalEntity(id = "3", earTag = "A-002", nickname = "Nina"),
        )

        val byEarTag = repository.searchActive("A-001")
        val byNickname = repository.searchActive("Sol")
        val partial = repository.searchActive("A-00")

        assertEquals(listOf("1"), byEarTag.map { it.id })
        assertEquals(listOf("2"), byNickname.map { it.id })
        assertEquals(2, partial.size)
    }

    @Test
    fun observeActive_excludesSoftDeleted() = runBlocking {
        database.animalDao().insertAll(
            AnimalEntity(id = "1", earTag = "A-001"),
            AnimalEntity(id = "2", earTag = "A-002", isDeleted = true),
        )

        val active = repository.observeActive().first()

        assertEquals(1, active.size)
        assertEquals("1", active.first().id)
    }

    @Test
    fun searchActive_handlesLargeDataset() = runBlocking {
        val animals = (1..1000).map { i ->
            AnimalEntity(id = i.toString(), earTag = "E-${i}", nickname = "Cow $i")
        }
        database.animalDao().insertAll(*animals.toTypedArray())

        val results = repository.searchActive("E-500")

        assertEquals(1, results.size)
        assertEquals("500", results.first().id)
    }
}
