package com.farm.cattlemanager.feature.feed

import com.farm.cattlemanager.core.database.dao.StockBalance
import com.farm.cattlemanager.core.database.dao.StockLedgerDao
import com.farm.cattlemanager.core.database.entity.IngredientEntity
import com.farm.cattlemanager.core.database.entity.RecipeEntity
import com.farm.cattlemanager.core.database.entity.StockLedgerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedRepositoryTest {

    @Test
    fun `calculateRecipeCost sums line costs correctly`() = runBlocking {
        val (repo, ingredientDao) = createTestRepository()

        // Setup ingredients
        val corn = IngredientEntity(id = "corn", name = "Maíz", unit = "kg", unitCost = 0.50)
        val soy = IngredientEntity(id = "soy", name = "Soya", unit = "kg", unitCost = 0.80)
        ingredientDao.insertAll(corn, soy)

        val items = listOf(
            FeedRepository.RecipeItem("corn", 10.0),
            FeedRepository.RecipeItem("soy", 5.0),
        )

        val cost = repo.calculateRecipeCost(items)

        assertEquals(9.0, cost.totalCost, 0.001) // 10 * 0.50 + 5 * 0.80 = 5 + 4 = 9
        assertEquals(2, cost.items.size)
        assertEquals(5.0, cost.items[0].lineCost, 0.001) // corn: 10 * 0.50
        assertEquals(4.0, cost.items[1].lineCost, 0.001) // soy: 5 * 0.80
    }

    @Test
    fun `validateRecipeItems rejects negative quantities`() = runBlocking {
        val (repo, ingredientDao) = createTestRepository()
        val corn = IngredientEntity(id = "corn", name = "Maíz", unit = "kg", unitCost = 0.50)
        ingredientDao.insertAll(corn)

        val items = listOf(FeedRepository.RecipeItem("corn", -5.0))
        val errors = repo.validateRecipeItems(items)

        assertTrue(errors.any { it.contains("positive") })
    }

    @Test
    fun `validateRecipeItems rejects missing ingredients`() = runBlocking {
        val (repo, _) = createTestRepository()

        val items = listOf(FeedRepository.RecipeItem("missing", 10.0))
        val errors = repo.validateRecipeItems(items)

        assertTrue(errors.any { it.contains("not found") })
    }

    @Test
    fun `validateRecipeItems accepts valid items`() = runBlocking {
        val (repo, ingredientDao) = createTestRepository()
        val corn = IngredientEntity(id = "corn", name = "Maíz", unit = "kg", unitCost = 0.50)
        ingredientDao.insertAll(corn)

        val items = listOf(FeedRepository.RecipeItem("corn", 10.0))
        val errors = repo.validateRecipeItems(items)

        assertTrue(errors.isEmpty())
    }

    // Test helper to create in-memory repository
    private fun createTestRepository(): Pair<FeedRepository, FakeIngredientDao> {
        val ingredientDao = FakeIngredientDao()
        val recipeDao = FakeRecipeDao()
        val stockLedgerDao = FakeStockLedgerDao()
        return Pair(
            FeedRepository(
                ingredientDao = ingredientDao,
                recipeDao = recipeDao,
                stockLedgerDao = stockLedgerDao,
            ),
            ingredientDao
        )
    }

    // Simple fakes for testing pure logic
    private class FakeIngredientDao : com.farm.cattlemanager.core.database.dao.IngredientDao {
        private val map = java.util.concurrent.ConcurrentHashMap<String, IngredientEntity>()

        override suspend fun insertAll(vararg ingredients: IngredientEntity) {
            ingredients.forEach { map[it.id] = it }
        }

        override suspend fun updateAll(vararg ingredients: IngredientEntity) {
            ingredients.forEach { map[it.id] = it }
        }

        override suspend fun upsert(ingredient: IngredientEntity) {
            map[ingredient.id] = ingredient
        }

        override fun observeAllActive(): Flow<List<IngredientEntity>> {
            return flowOf(map.values.filter { !it.isDeleted }.toList())
        }

        override fun observeById(id: String): Flow<IngredientEntity?> {
            return flowOf(map[id])
        }

        override suspend fun getById(id: String): IngredientEntity? = map[id]

        override suspend fun getPendingSync(lastSyncAt: Long): List<IngredientEntity> {
            return map.values.filter { it.updatedAt > lastSyncAt || it.isDeleted }.toList()
        }

        override suspend fun getEligibleForPurge(cutoff: Long): List<IngredientEntity> {
            return map.values.filter { it.isDeleted && it.updatedAt < cutoff }.toList()
        }

        override suspend fun softDeleteByIds(ids: List<String>) {
            ids.forEach { id ->
                map[id]?.let { map[id] = it.copy(isDeleted = true) }
            }
        }
    }

    private class FakeRecipeDao : com.farm.cattlemanager.core.database.dao.RecipeDao {
        private val map = java.util.concurrent.ConcurrentHashMap<String, RecipeEntity>()

        override suspend fun insertAll(vararg recipes: RecipeEntity) {
            recipes.forEach { map[it.id] = it }
        }

        override suspend fun updateAll(vararg recipes: RecipeEntity) {
            recipes.forEach { map[it.id] = it }
        }

        override suspend fun upsert(recipe: RecipeEntity) {
            map[recipe.id] = recipe
        }

        override fun observeAllActive(): Flow<List<RecipeEntity>> = flowOf(map.values.filter { !it.isDeleted }.toList())
        override fun observeById(id: String): Flow<RecipeEntity?> = flowOf(map[id])
        override suspend fun getById(id: String): RecipeEntity? = map[id]

        override suspend fun getPendingSync(lastSyncAt: Long): List<RecipeEntity> {
            return map.values.filter { it.updatedAt > lastSyncAt || it.isDeleted }.toList()
        }

        override suspend fun getEligibleForPurge(cutoff: Long): List<RecipeEntity> {
            return map.values.filter { it.isDeleted && it.updatedAt < cutoff }.toList()
        }

        override suspend fun softDeleteByIds(ids: List<String>) {
            ids.forEach { id ->
                map[id]?.let { map[id] = it.copy(isDeleted = true) }
            }
        }
    }

    private class FakeStockLedgerDao : StockLedgerDao {
        private val map = java.util.concurrent.ConcurrentHashMap<String, StockLedgerEntity>()

        override suspend fun insertAll(vararg entries: StockLedgerEntity) {
            entries.forEach { map[it.id] = it }
        }

        override suspend fun upsert(entry: StockLedgerEntity) {
            map[entry.id] = entry
        }

        override suspend fun getById(id: String): StockLedgerEntity? = map[id]

        override suspend fun getPendingSync(lastSyncAt: Long): List<StockLedgerEntity> {
            return map.values.filter { it.updatedAt > lastSyncAt || it.isDeleted }.toList()
        }

        override suspend fun getEligibleForPurge(cutoff: Long): List<StockLedgerEntity> {
            return map.values.filter { it.isDeleted && it.updatedAt < cutoff }.toList()
        }

        override suspend fun softDeleteByIds(ids: List<String>) {
            ids.forEach { id ->
                map[id]?.let { map[id] = it.copy(isDeleted = true) }
            }
        }

        override suspend fun balanceFor(ingredientId: String): Double = 0.0
        override fun observeBalanceFor(ingredientId: String): Flow<StockBalance> = flowOf(StockBalance(0.0))
    }
}