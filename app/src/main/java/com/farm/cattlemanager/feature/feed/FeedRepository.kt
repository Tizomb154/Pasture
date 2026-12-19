package com.farm.cattlemanager.feature.feed

import com.farm.cattlemanager.core.database.dao.IngredientDao
import com.farm.cattlemanager.core.database.dao.RecipeDao
import com.farm.cattlemanager.core.database.dao.StockLedgerDao
import com.farm.cattlemanager.core.database.entity.IngredientEntity
import com.farm.cattlemanager.core.database.entity.RecipeEntity
import com.farm.cattlemanager.core.database.entity.StockLedgerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID

class FeedRepository(
    private val ingredientDao: IngredientDao,
    private val recipeDao: RecipeDao,
    private val stockLedgerDao: StockLedgerDao,
) {

    // Ingredients
    fun observeAllIngredients(): Flow<List<IngredientEntity>> = ingredientDao.observeAllActive()

    fun observeIngredientById(id: String): Flow<IngredientEntity?> = ingredientDao.observeById(id)

    suspend fun saveIngredient(ingredient: IngredientEntity) {
        ingredientDao.insertAll(ingredient)
    }

    suspend fun deleteIngredient(id: String) {
        val ingredient = ingredientDao.getById(id)?.copy(isDeleted = true)
        ingredient?.let { ingredientDao.updateAll(it) }
    }

    // Stock Ledger - append-only
    suspend fun addStockEntry(
        ingredientId: String,
        delta: Double,
        reason: String,
        refId: String? = null,
        userId: String = ""
    ) {
        val entry = StockLedgerEntity(
            id = UUID.randomUUID().toString(),
            ingredientId = ingredientId,
            delta = delta,
            reason = reason,
            refId = refId,
            updatedAt = System.currentTimeMillis(),
            updatedBy = userId,
        )
        stockLedgerDao.insertAll(entry)
    }

    suspend fun getStockBalance(ingredientId: String): Double = stockLedgerDao.balanceFor(ingredientId)

    fun observeStockBalance(ingredientId: String): Flow<Double> = stockLedgerDao.observeBalanceFor(ingredientId).map { it.balance }.distinctUntilChanged()

    // Recipes
    fun observeAllRecipes(): Flow<List<RecipeEntity>> = recipeDao.observeAllActive()

    fun observeRecipeById(id: String): Flow<RecipeEntity?> = recipeDao.observeById(id)

    suspend fun saveRecipe(recipe: RecipeEntity) {
        recipeDao.insertAll(recipe)
    }

    suspend fun deleteRecipe(id: String) {
        val recipe = recipeDao.getById(id)?.copy(isDeleted = true)
        recipe?.let { recipeDao.updateAll(it) }
    }

    // Combined data for UI
    fun observeIngredientsWithStock(): Flow<List<IngredientWithStock>> {
        return ingredientDao.observeAllActive().flatMapLatest { ingredients: List<IngredientEntity> ->
            val flows = ingredients.map { ingredient: IngredientEntity ->
                observeStockBalance(ingredient.id).map { balance: Double ->
                    IngredientWithStock(ingredient = ingredient, currentStock = balance)
                }
            }
            combine(flows) { results: Array<IngredientWithStock> -> results.toList() }
        }
    }

    data class IngredientWithStock(
        val ingredient: IngredientEntity,
        val currentStock: Double,
    )

    // Recipe cost calculation
    data class RecipeItem(
        val ingredientId: String,
        val quantity: Double,
    )

    data class RecipeCostBreakdown(
        val totalCost: Double,
        val items: List<RecipeItemCost>,
    )

    data class RecipeItemCost(
        val ingredientId: String,
        val ingredientName: String,
        val quantity: Double,
        val unit: String,
        val unitCost: Double,
        val lineCost: Double,
    )

    suspend fun calculateRecipeCost(items: List<RecipeItem>): RecipeCostBreakdown {
        var totalCost = 0.0
        val itemCosts = mutableListOf<RecipeItemCost>()

        for (item in items) {
            val ingredient = ingredientDao.getById(item.ingredientId)
            if (ingredient != null) {
                val lineCost = item.quantity * ingredient.unitCost
                totalCost += lineCost
                itemCosts.add(RecipeItemCost(
                    ingredientId = ingredient.id,
                    ingredientName = ingredient.name,
                    quantity = item.quantity,
                    unit = ingredient.unit,
                    unitCost = ingredient.unitCost,
                    lineCost = lineCost,
                ))
            }
        }

        return RecipeCostBreakdown(totalCost = totalCost, items = itemCosts)
    }

    // Validate recipe items (no negative quantities, all ingredients exist)
    suspend fun validateRecipeItems(items: List<RecipeItem>): List<String> {
        val errors = mutableListOf<String>()
        for (item in items) {
            if (item.quantity <= 0) {
                errors.add("Quantity must be positive for ingredient ${item.ingredientId}")
            }
            val ingredient = ingredientDao.getById(item.ingredientId)
            if (ingredient == null) {
                errors.add("Ingredient ${item.ingredientId} not found")
            }
        }
        return errors
    }
}