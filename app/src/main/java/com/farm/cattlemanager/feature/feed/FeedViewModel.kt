package com.farm.cattlemanager.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.EventType
import com.farm.cattlemanager.core.database.entity.MilkLogEntity
import com.farm.cattlemanager.core.database.entity.RecipeEntity
import com.farm.cattlemanager.core.database.entity.Shift
import com.farm.cattlemanager.core.database.dao.EventDao
import com.farm.cattlemanager.core.database.dao.MilkLogDao
import com.google.gson.Gson
import java.util.UUID

// Feed state
data class FeedState(
    val ingredients: List<FeedRepository.IngredientWithStock> = emptyList(),
    val recipes: List<RecipeEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

// Milk log state
data class MilkLogState(
    val recentLogs: List<MilkLogEntity> = emptyList(),
    val activeWithdrawals: Set<String> = emptySet(), // animalIds with active medication
    val isLoading: Boolean = false,
    val error: String? = null,
)

class FeedViewModel(
    private val feedRepository: FeedRepository,
    private val eventDao: EventDao,
    private val milkLogDao: MilkLogDao,
) : ViewModel() {

    private val _ingredients = MutableStateFlow<List<FeedRepository.IngredientWithStock>>(emptyList())
    private val _recipes = MutableStateFlow<List<RecipeEntity>>(emptyList())
    private val _recentLogs = MutableStateFlow<List<MilkLogEntity>>(emptyList())
    private val _activeWithdrawals = MutableStateFlow<Set<String>>(emptySet())

    val feedState = combine(_ingredients, _recipes) { ingredients, recipes ->
        FeedState(ingredients = ingredients, recipes = recipes)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = FeedState(),
    )

    val milkLogState = combine(_recentLogs, _activeWithdrawals) { logs, withdrawals ->
        MilkLogState(recentLogs = logs, activeWithdrawals = withdrawals)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = MilkLogState(),
    )

    init {
        loadData()
        observeWithdrawals()
    }

    private fun loadData() {
        viewModelScope.launch {
            _ingredients.value = feedRepository.observeIngredientsWithStock().first()
            _recipes.value = feedRepository.observeAllRecipes().first()
        }
    }

    private fun observeWithdrawals() {
        viewModelScope.launch {
            eventDao.observeAllPending().collect { events ->
                val withdrawalAnimals = events
                    .filter { it.type == EventType.MEDICATION && it.completedAt == null }
                    .map { it.animalId }
                    .toSet()
                _activeWithdrawals.value = withdrawalAnimals
            }
        }
    }

    // Ingredient operations
    fun addIngredient(name: String, unit: String, unitCost: Double, userId: String) {
        viewModelScope.launch {
            val ingredient = com.farm.cattlemanager.core.database.entity.IngredientEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                unit = unit,
                unitCost = unitCost,
                updatedAt = System.currentTimeMillis(),
                updatedBy = userId,
            )
            feedRepository.saveIngredient(ingredient)
            _ingredients.value = feedRepository.observeIngredientsWithStock().first()
        }
    }

    fun updateIngredient(ingredient: com.farm.cattlemanager.core.database.entity.IngredientEntity) {
        viewModelScope.launch {
            feedRepository.saveIngredient(ingredient.copy(updatedAt = System.currentTimeMillis()))
            _ingredients.value = feedRepository.observeIngredientsWithStock().first()
        }
    }

    fun deleteIngredient(id: String) {
        viewModelScope.launch {
            feedRepository.deleteIngredient(id)
            _ingredients.value = feedRepository.observeIngredientsWithStock().first()
        }
    }

    // Stock operations
    fun addStock(ingredientId: String, delta: Double, reason: String, userId: String) {
        viewModelScope.launch {
            feedRepository.addStockEntry(ingredientId, delta, reason, userId = userId)
            _ingredients.value = feedRepository.observeIngredientsWithStock().first()
        }
    }

    // Recipe operations
    fun addRecipe(name: String, items: List<FeedRepository.RecipeItem>, userId: String) {
        viewModelScope.launch {
            val costBreakdown = feedRepository.calculateRecipeCost(items)
            val recipe = RecipeEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                itemsJson = Gson().toJson(items),
                totalCost = costBreakdown.totalCost,
                updatedAt = System.currentTimeMillis(),
                updatedBy = userId,
            )
            feedRepository.saveRecipe(recipe)
            _recipes.value = feedRepository.observeAllRecipes().first()
        }
    }

    fun updateRecipe(recipe: RecipeEntity, items: List<FeedRepository.RecipeItem>) {
        viewModelScope.launch {
            val costBreakdown = feedRepository.calculateRecipeCost(items)
            val updatedRecipe = recipe.copy(
                itemsJson = Gson().toJson(items),
                totalCost = costBreakdown.totalCost,
                updatedAt = System.currentTimeMillis(),
            )
            feedRepository.saveRecipe(updatedRecipe)
            _recipes.value = feedRepository.observeAllRecipes().first()
        }
    }

    fun deleteRecipe(id: String) {
        viewModelScope.launch {
            feedRepository.deleteRecipe(id)
            _recipes.value = feedRepository.observeAllRecipes().first()
        }
    }

    // Milk logging
    fun observeRecentLogs(animalId: String?) {
        if (animalId != null) {
            viewModelScope.launch {
                milkLogDao.observeRecentByAnimal(animalId).collect { logs ->
                    _recentLogs.value = logs
                }
            }
        }
    }

    fun logMilk(
        animalId: String?,
        lot: String?,
        date: Long,
        shift: Shift,
        liters: Double,
        userId: String
    ) {
        viewModelScope.launch {
            // Check withdrawal
            val hasWithdrawal = animalId?.let { _activeWithdrawals.value.contains(it) } ?: false

            val log = MilkLogEntity(
                id = UUID.randomUUID().toString(),
                animalId = animalId,
                lot = lot,
                date = date,
                shift = shift,
                liters = liters,
                withdrawalFlag = hasWithdrawal,
                updatedAt = System.currentTimeMillis(),
                updatedBy = userId,
            )
            milkLogDao.insertAll(log)
        }
    }
}