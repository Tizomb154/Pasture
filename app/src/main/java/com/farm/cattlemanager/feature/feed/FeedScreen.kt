package com.farm.cattlemanager.feature.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farm.cattlemanager.R
import com.farm.cattlemanager.core.database.entity.IngredientEntity
import com.farm.cattlemanager.core.database.entity.MilkLogEntity
import com.farm.cattlemanager.core.database.entity.RecipeEntity
import com.farm.cattlemanager.core.database.entity.Shift
import com.farm.cattlemanager.core.ui.FarmTheme
import com.farm.cattlemanager.core.ui.UiTokens
import com.farm.cattlemanager.feature.feed.FeedRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: FeedViewModel = viewModel(),
    onNavigateToCalendar: () -> Unit = {},
) {
    var selectedTab by remember { mutableStateOf(FeedTab.INGREDIENTS) }
    val feedState by viewModel.feedState.collectAsStateWithLifecycle()
    val milkState by viewModel.milkLogState.collectAsStateWithLifecycle()

    FarmTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
        ) {
            TopAppBar(
                title = { Text(stringResource(R.string.feed_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                actions = {
                    IconButton(onClick = onNavigateToCalendar) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = stringResource(R.string.calendar_title),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            )

            // Tab row
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .height(48.dp)
            ) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FeedTab.values().forEach { tab ->
                        Text(
                            text = stringResource(tab.titleRes),
                            fontSize = UiTokens.FontSizeSM,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == tab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(UiTokens.SpacingMD)
                                .background(
                                    if (selectedTab == tab) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                                .fillMaxWidth()
                                .clickable { selectedTab = tab },
                        )
                    }
                }
            }

            // Tab content
            when (selectedTab) {
                FeedTab.INGREDIENTS -> IngredientsTab(
                    ingredients = feedState.ingredients,
                    onAddIngredient = { name, unit, cost -> viewModel.addIngredient(name, unit, cost, "user") },
                    onUpdateIngredient = { viewModel.updateIngredient(it) },
                    onDeleteIngredient = { viewModel.deleteIngredient(it) },
                    onAddStock = { ingredientId, delta, reason -> viewModel.addStock(ingredientId, delta, reason, "user") },
                )
                FeedTab.RECIPES -> RecipesTab(
                    recipes = feedState.recipes,
                    ingredients = feedState.ingredients.map { it.ingredient },
                    onAddRecipe = { name, items -> viewModel.addRecipe(name, items, "user") },
                    onUpdateRecipe = { recipe, items -> viewModel.updateRecipe(recipe, items) },
                    onDeleteRecipe = { viewModel.deleteRecipe(it) },
                )
                FeedTab.MILKING -> MilkingTab(
                    recentLogs = milkState.recentLogs,
                    activeWithdrawals = milkState.activeWithdrawals,
                    onLogMilk = { animalId, lot, date, shift, liters ->
                        viewModel.logMilk(animalId, lot, date, shift, liters, "user")
                    },
                )
            }
        }
    }
}

private enum class FeedTab(val titleRes: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    INGREDIENTS(R.string.feed_tab_ingredients, Icons.Filled.Inventory),
    RECIPES(R.string.feed_tab_recipes, Icons.Filled.LocalDining),
    MILKING(R.string.feed_tab_milking, Icons.Filled.LocalDrink),
}

// Ingredients Tab
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IngredientsTab(
    ingredients: List<FeedRepository.IngredientWithStock>,
    onAddIngredient: (String, String, Double) -> Unit,
    onUpdateIngredient: (com.farm.cattlemanager.core.database.entity.IngredientEntity) -> Unit,
    onDeleteIngredient: (String) -> Unit,
    onAddStock: (String, Double, String) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf("kg") }
    var newCost by remember { mutableStateOf("") }
    var editingIngredient: com.farm.cattlemanager.core.database.entity.IngredientEntity? by remember { mutableStateOf(null) }
    var editName by remember { mutableStateOf("") }
    var editUnit by remember { mutableStateOf("") }
    var editCost by remember { mutableStateOf("") }
    var showStockDialog: FeedRepository.IngredientWithStock? by remember { mutableStateOf(null) }
    var stockDelta by remember { mutableStateOf("") }
    var stockReason by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(UiTokens.SpacingMD),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
    ) {
        if (ingredients.isEmpty()) {
            item {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.Text(
                        text = stringResource(R.string.empty_ingredients),
                        fontSize = UiTokens.FontSizeLG,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(ingredients, key = { it.ingredient.id }) { item ->
                IngredientCard(
                    item = item,
                    onEdit = { ingredient ->
                        editingIngredient = ingredient
                        editName = ingredient.name
                        editUnit = ingredient.unit
                        editCost = ingredient.unitCost.toString()
                    },
                    onDelete = { onDeleteIngredient(it.ingredient.id) },
                    onAddStock = { showStockDialog = it },
                )
            }
        }

        item {
            FloatingActionButton(
                onClick = {
                    newName = ""
                    newUnit = "kg"
                    newCost = ""
                    showAddDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add))
                Text(stringResource(R.string.action_add))
            }
        }
    }

    // Add ingredient dialog
    if (showAddDialog) {
        AddIngredientDialog(
            name = newName,
            unit = newUnit,
            cost = newCost,
            onNameChange = { newName = it },
            onUnitChange = { newUnit = it },
            onCostChange = { newCost = it },
            onConfirm = {
                if (newName.isNotBlank() && newCost.toDoubleOrNull() != null) {
                    onAddIngredient(newName, newUnit, newCost.toDouble())
                    showAddDialog = false
                }
            },
            onDismiss = { showAddDialog = false },
        )
    }

    // Edit ingredient dialog
    if (editingIngredient != null) {
        EditIngredientDialog(
            ingredient = editingIngredient!!,
            name = editName,
            unit = editUnit,
            cost = editCost,
            onNameChange = { editName = it },
            onUnitChange = { editUnit = it },
            onCostChange = { editCost = it },
            onConfirm = {
                editCost.toDoubleOrNull()?.let { cost ->
                    onUpdateIngredient(editingIngredient!!.copy(
                        name = editName,
                        unit = editUnit,
                        unitCost = cost,
                        updatedAt = System.currentTimeMillis(),
                    ))
                    editingIngredient = null
                }
            },
            onDismiss = { editingIngredient = null },
        )
    }

    // Add stock dialog
    if (showStockDialog != null) {
        val item = showStockDialog!!
        AddStockDialog(
            ingredientName = item.ingredient.name,
            currentStock = item.currentStock,
            unit = item.ingredient.unit,
            delta = stockDelta,
            reason = stockReason,
            onDeltaChange = { stockDelta = it },
            onReasonChange = { stockReason = it },
            onConfirm = {
                stockDelta.toDoubleOrNull()?.let { delta ->
                    if (stockReason.isNotBlank()) {
                        onAddStock(item.ingredient.id, delta, stockReason)
                        showStockDialog = null
                        stockDelta = ""
                        stockReason = ""
                    }
                }
            },
            onDismiss = { showStockDialog = null },
        )
    }
}

@Composable
private fun IngredientCard(
    item: FeedRepository.IngredientWithStock,
    onEdit: (com.farm.cattlemanager.core.database.entity.IngredientEntity) -> Unit,
    onDelete: (FeedRepository.IngredientWithStock) -> Unit,
    onAddStock: (FeedRepository.IngredientWithStock) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(UiTokens.SpacingMD),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.ingredient.name,
                    fontSize = UiTokens.FontSizeMD,
                    fontWeight = FontWeight.Bold,
                )
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
                ) {
                    IconButton(onClick = { onAddStock(item) }) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.ingredient_add_stock))
                    }
                    IconButton(onClick = { onEdit(item.ingredient) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Text(
                text = "${item.currentStock} ${item.ingredient.unit} · $${item.ingredient.unitCost}/${item.ingredient.unit}",
                fontSize = UiTokens.FontSizeSM,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Recipes Tab
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipesTab(
    recipes: List<RecipeEntity>,
    ingredients: List<com.farm.cattlemanager.core.database.entity.IngredientEntity>,
    onAddRecipe: (String, List<FeedRepository.RecipeItem>) -> Unit,
    onUpdateRecipe: (RecipeEntity, List<FeedRepository.RecipeItem>) -> Unit,
    onDeleteRecipe: (String) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var recipeName by remember { mutableStateOf("") }
    var recipeItems by remember { mutableStateOf<List<FeedRepository.RecipeItem>>(emptyList()) }
    var editingRecipe: RecipeEntity? by remember { mutableStateOf(null) }
    var editRecipeName by remember { mutableStateOf("") }
    var editRecipeItems by remember { mutableStateOf<List<FeedRepository.RecipeItem>>(emptyList()) }

    val ingredientMap = ingredients.associateBy { it.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(UiTokens.SpacingMD),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
    ) {
        if (recipes.isEmpty()) {
            item {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(R.string.empty_recipes), fontSize = UiTokens.FontSizeLG, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    ingredientMap = ingredientMap,
                    onEdit = { r ->
                        editingRecipe = r
                        editRecipeName = r.name
                        editRecipeItems = com.google.gson.Gson().fromJson(r.itemsJson, RecipeItemArray::class.java).items.toMutableList()
                    },
                    onDelete = { onDeleteRecipe(it.id) },
                )
            }
        }

        item {
            FloatingActionButton(
                onClick = {
                    recipeName = ""
                    recipeItems = emptyList()
                    showAddDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add))
                Text(stringResource(R.string.action_add))
            }
        }
    }

    // Add/Edit recipe dialog
    val isEditing = editingRecipe != null
    val currentName = if (isEditing) editRecipeName else recipeName
    val currentItems = if (isEditing) editRecipeItems else recipeItems
    val currentItemsMutable = remember { androidx.compose.runtime.mutableStateListOf<FeedRepository.RecipeItem>().apply { addAll(currentItems) } }

    if (showAddDialog || isEditing) {
        RecipeDialog(
            isEditing = isEditing,
            recipeName = currentName,
            items = currentItemsMutable.toList(),
            ingredients = ingredients,
            ingredientMap = ingredientMap,
            onNameChange = { name ->
                if (isEditing) editRecipeName = name else recipeName = name
            },
            onItemsChange = { currentItemsMutable.clear(); currentItemsMutable.addAll(it) },
            onAddItem = {
                currentItemsMutable.add(FeedRepository.RecipeItem(
                    ingredientId = ingredients.firstOrNull()?.id ?: "",
                    quantity = 1.0,
                ))
            },
            onConfirm = {
                if (currentName.isNotBlank() && currentItemsMutable.isNotEmpty()) {
                    val itemsToSave = currentItemsMutable.toList()
                    if (isEditing) {
                        onUpdateRecipe(editingRecipe!!, itemsToSave)
                    } else {
                        onAddRecipe(currentName, itemsToSave)
                    }
                    showAddDialog = false
                    editingRecipe = null
                }
            },
            onDismiss = { showAddDialog = false; editingRecipe = null },
        )
    }
}

@Composable
private fun RecipeCard(
    recipe: RecipeEntity,
    ingredientMap: Map<String, com.farm.cattlemanager.core.database.entity.IngredientEntity>,
    onEdit: (RecipeEntity) -> Unit,
    onDelete: (RecipeEntity) -> Unit,
) {
    val items = com.google.gson.Gson().fromJson(recipe.itemsJson, RecipeItemArray::class.java).items

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(UiTokens.SpacingMD),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            ) {
                Text(text = recipe.name, fontSize = UiTokens.FontSizeMD, fontWeight = FontWeight.Bold)
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS)) {
                    IconButton(onClick = { onEdit(recipe) }) { Icon(Icons.Filled.Edit, contentDescription = "Editar") }
                    IconButton(onClick = { onDelete(recipe) }) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error) }
                }
            }
            val size = items.size
            for (index in 0 until size) {
                val item: FeedRepository.RecipeItem = items[index]
                val ingredient = ingredientMap[item.ingredientId]
                Text(
                    text = "  ${item.quantity} ${ingredient?.unit ?: ""} de ${ingredient?.name ?: item.ingredientId}",
                    fontSize = UiTokens.FontSizeSM,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = String.format(stringResource(R.string.recipe_total_cost), recipe.totalCost), fontSize = UiTokens.FontSizeSM, fontWeight = FontWeight.Bold)
        }
    }
}

// Helper class for Gson
private data class RecipeItemArray(val items: List<FeedRepository.RecipeItem>)

// Dialog Composables for RecipesTab
@Composable
private fun RecipeDialog(
    isEditing: Boolean,
    recipeName: String,
    items: List<FeedRepository.RecipeItem>,
    ingredients: List<IngredientEntity>,
    ingredientMap: Map<String, IngredientEntity>,
    onNameChange: (String) -> Unit,
    onItemsChange: (List<FeedRepository.RecipeItem>) -> Unit,
    onAddItem: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val totalCost = items.sumOf { item: FeedRepository.RecipeItem ->
        ingredientMap[item.ingredientId]?.let { it.unitCost * item.quantity } ?: 0.0
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Editar Receta" else "Nueva Receta") },
        text = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                // androidx.compose.material3.TextField(
                //     value = recipeName,
                //     onValueChange = onNameChange,
                //     label = { Text(stringResource(R.string.recipe_name)) },
                //     modifier = Modifier.fillMaxWidth()
                // )
                // androidx.compose.material3.Text(
                //     text = "Costo estimado: $${totalCost:.2f}",
                //     fontSize = UiTokens.FontSizeMD,
                //     fontWeight = FontWeight.Bold
                // )
                androidx.compose.material3.OutlinedButton(
                    onClick = onAddItem,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.recipe_add_item))
                }
                // RecipeItemsList(
                //     items = items,
                //     ingredientMap = ingredientMap,
                //     onItemsChange = onItemsChange
                // )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun RecipeItemsList(
    items: List<FeedRepository.RecipeItem>,
    ingredientMap: Map<String, IngredientEntity>,
    onItemsChange: (List<FeedRepository.RecipeItem>) -> Unit,
) {
    androidx.compose.foundation.layout.Column(
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
    ) {
        val size = items.size
        for (index in 0 until size) {
            val item: FeedRepository.RecipeItem = items[index]
            val ingredient = ingredientMap[item.ingredientId]
            RecipeItemRow(
                index = index,
                item = item,
                ingredient = ingredient,
                onItemsChange = onItemsChange
            )
        }
    }
}

@Composable
private fun RecipeItemRow(
    index: Int,
    item: FeedRepository.RecipeItem,
    ingredient: IngredientEntity?,
    onItemsChange: (List<FeedRepository.RecipeItem>) -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
    ) {
        androidx.compose.material3.OutlinedTextField(
            value = item.ingredientId,
            onValueChange = { newId ->
                // Update logic - simplified for now
            },
            label = { Text("Ingrediente") },
            modifier = Modifier.weight(1f),
        )
        androidx.compose.material3.OutlinedTextField(
            value = item.quantity.toString(),
            onValueChange = { qty ->
                qty.toDoubleOrNull()?.let {
                    // Update logic - simplified for now
                }
            },
            label = { Text(stringResource(R.string.recipe_item_quantity)) },
            modifier = Modifier.weight(1f),
        )
        if (ingredient != null) {
            Text("${ingredient.name} (${ingredient.unit}) - $${ingredient.unitCost}/${ingredient.unit}", fontSize = UiTokens.FontSizeXS, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = {
            // Remove logic - simplified for now
        }) {
            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
        }
    }
}

// Dialog Composables for IngredientsTab
@Composable
private fun AddIngredientDialog(
    name: String,
    unit: String,
    cost: String,
    onNameChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feed_tab_ingredients)) },
        text = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.ingredient_name)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = unit,
                    onValueChange = onUnitChange,
                    label = { Text(stringResource(R.string.ingredient_unit)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = cost,
                    onValueChange = onCostChange,
                    label = { Text(stringResource(R.string.ingredient_unit_cost)) },
                            modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun EditIngredientDialog(
    ingredient: com.farm.cattlemanager.core.database.entity.IngredientEntity,
    name: String,
    unit: String,
    cost: String,
    onNameChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Ingrediente") },
        text = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.ingredient_name)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = unit,
                    onValueChange = onUnitChange,
                    label = { Text(stringResource(R.string.ingredient_unit)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = cost,
                    onValueChange = onCostChange,
                    label = { Text(stringResource(R.string.ingredient_unit_cost)) },
                            modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun AddStockDialog(
    ingredientName: String,
    currentStock: Double,
    unit: String,
    delta: String,
    reason: String,
    onDeltaChange: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Stock: $ingredientName") },
        text = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                Text("Stock actual: $currentStock $unit", fontSize = UiTokens.FontSizeMD)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = delta,
                    onValueChange = onDeltaChange,
                    label = { Text(stringResource(R.string.ingredient_stock_delta)) },
                            modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = reason,
                    onValueChange = onReasonChange,
                    label = { Text(stringResource(R.string.ingredient_stock_reason)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

// Milking Tab
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MilkingTab(
    recentLogs: List<MilkLogEntity>,
    activeWithdrawals: Set<String>,
    onLogMilk: (String?, String?, Long, Shift, Double) -> Unit,
) {
    var showLogDialog by remember { mutableStateOf(false) }
    var selectedAnimal by remember { mutableStateOf<String?>(null) }
    var selectedLot by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedShift by remember { mutableStateOf(Shift.AM) }
    var liters by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(UiTokens.SpacingMD),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
    ) {
        if (recentLogs.isEmpty()) {
            item {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(R.string.empty_milk_logs), fontSize = UiTokens.FontSizeLG, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(recentLogs, key = { it.id }) { log ->
                MilkLogCard(log = log, activeWithdrawals = activeWithdrawals)
            }
        }

        item {
            FloatingActionButton(
                onClick = {
                    liters = ""
                    selectedAnimal = null
                    selectedLot = null
                    selectedDate = System.currentTimeMillis()
                    selectedShift = Shift.AM
                    showLogDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add))
                Text("Registrar Ordeño")
            }
        }
    }

    // Log milk dialog
    if (showLogDialog) {
        val hasWithdrawal = selectedAnimal?.let { activeWithdrawals.contains(it) } ?: false

        MilkLogDialog(
            hasWithdrawal = hasWithdrawal,
            selectedAnimal = selectedAnimal,
            selectedLot = selectedLot,
            selectedDate = selectedDate,
            selectedShift = selectedShift,
            liters = liters,
            onAnimalChange = { selectedAnimal = it?.takeIf { it.isNotBlank() } },
            onLotChange = { selectedLot = it?.takeIf { it.isNotBlank() } },
            onShiftToggle = { selectedShift = if (selectedShift == Shift.AM) Shift.PM else Shift.AM },
            onLitersChange = { liters = it },
            onConfirm = {
                liters.toDoubleOrNull()?.let { l ->
                    onLogMilk(selectedAnimal, selectedLot, selectedDate, selectedShift, l)
                    showLogDialog = false
                }
            },
            onDismiss = { showLogDialog = false },
        )
    }
}

@Composable
private fun MilkLogDialog(
    hasWithdrawal: Boolean,
    selectedAnimal: String?,
    selectedLot: String?,
    selectedDate: Long,
    selectedShift: Shift,
    liters: String,
    onAnimalChange: (String?) -> Unit,
    onLotChange: (String?) -> Unit,
    onShiftToggle: () -> Unit,
    onLitersChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Ordeño") },
        text = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                if (hasWithdrawal) {
                    Text(stringResource(R.string.milk_log_warning_withdrawal), fontSize = UiTokens.FontSizeSM, color = MaterialTheme.colorScheme.error)
                }
                androidx.compose.material3.TextField(
                    value = selectedAnimal ?: "",
                    onValueChange = onAnimalChange,
                    label = { Text(stringResource(R.string.milk_log_animal)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = selectedLot ?: "",
                    onValueChange = onLotChange,
                    label = { Text(stringResource(R.string.milk_log_lot)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.OutlinedButton(
                    onClick = onShiftToggle,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Turno: ${if (selectedShift == Shift.AM) "AM" else "PM"}")
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(UiTokens.SpacingMD))
                androidx.compose.material3.TextField(
                    value = liters,
                    onValueChange = onLitersChange,
                    label = { Text(stringResource(R.string.milk_log_liters)) },
                            modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun MilkLogCard(log: MilkLogEntity, activeWithdrawals: Set<String>) {
    val hasWithdrawal = activeWithdrawals.contains(log.animalId ?: "")
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = log.date }
    val dateStr = String.format("%02d/%02d/%04d", cal.get(java.util.Calendar.DAY_OF_MONTH), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.YEAR))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
        colors = if (hasWithdrawal) androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer) else androidx.compose.material3.CardDefaults.cardColors(),
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(UiTokens.SpacingMD),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            ) {
                Text(text = "${log.animalId ?: log.lot ?: "Sin ID"}", fontSize = UiTokens.FontSizeMD, fontWeight = FontWeight.Bold)
                Text(text = "${log.liters} L", fontSize = UiTokens.FontSizeMD, fontWeight = FontWeight.Bold, color = if (hasWithdrawal) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary)
            }
            Text(text = "$dateStr · ${log.shift.name}", fontSize = UiTokens.FontSizeSM, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (hasWithdrawal) {
                Text(text = stringResource(R.string.milk_log_warning_withdrawal), fontSize = UiTokens.FontSizeXS, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}