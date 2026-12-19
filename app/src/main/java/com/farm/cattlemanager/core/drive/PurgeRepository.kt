package com.farm.cattlemanager.core.drive

import com.farm.cattlemanager.core.database.entity.*
import com.farm.cattlemanager.core.database.FarmDatabase
import com.farm.cattlemanager.core.preferences.PreferencesManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first

interface PurgeRepository {
    suspend fun purgeOldRecords(dryRun: Boolean): PurgeResult
}

data class PurgeResult(
    val success: Boolean,
    val message: String,
    val deletedAnimals: Int = 0,
    val deletedEvents: Int = 0,
    val deletedMilkLogs: Int = 0,
    val deletedReproCycles: Int = 0,
    val deletedIngredients: Int = 0,
    val deletedStockLedger: Int = 0,
    val deletedRecipes: Int = 0,
    val batchesProcessed: Int = 0
)

class DefaultPurgeRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val farmDatabase: FarmDatabase,
    private val preferencesManager: PreferencesManager
) : PurgeRepository {

    private val animalDao = farmDatabase.animalDao()
    private val eventDao = farmDatabase.eventDao()
    private val milkLogDao = farmDatabase.milkLogDao()
    private val reproCycleDao = farmDatabase.reproCycleDao()
    private val ingredientDao = farmDatabase.ingredientDao()
    private val stockLedgerDao = farmDatabase.stockLedgerDao()
    private val recipeDao = farmDatabase.recipeDao()
    private val syncStateDao = farmDatabase.syncStateDao()

    private val MAX_BATCH_SIZE = 400
    private val ELIGIBLE_DAYS = 30

    private suspend fun getFarmId(): String = preferencesManager.farmId.first()
        ?: throw IllegalStateException("Farm ID not set")

    override suspend fun purgeOldRecords(dryRun: Boolean): PurgeResult = withContext(Dispatchers.IO) {
        // Only ADMIN can purge (check via auth)
        val authRepository = com.farm.cattlemanager.core.auth.DefaultAuthRepository()
        val isAdmin = authRepository.isCurrentUserAdmin()
        if (!isAdmin && !dryRun) {
            PurgeResult(
                success = false,
                message = "Only ADMIN users can perform purge operations",
                deletedAnimals = 0,
                deletedEvents = 0,
                deletedMilkLogs = 0,
                deletedReproCycles = 0,
                deletedIngredients = 0,
                deletedStockLedger = 0,
                deletedRecipes = 0,
                batchesProcessed = 0
            )
        } else {
            val cutoffTimestamp = System.currentTimeMillis() - (ELIGIBLE_DAYS * 24 * 60 * 60 * 1000L)
            var totalBatches = 0
            var deletedAnimals = 0
            var deletedEvents = 0
            var deletedMilkLogs = 0
            var deletedReproCycles = 0
            var deletedIngredients = 0
            var deletedStockLedger = 0
            var deletedRecipes = 0

            val farmId = if (!dryRun) getFarmId() else ""

            // Purge animals (soft-deleted only, eligible age)
            val animalsResult = purgeAnimals(farmId, cutoffTimestamp, dryRun)
            deletedAnimals = animalsResult.deleted
            totalBatches += animalsResult.batches

            // Purge events
            val eventsResult = purgeEvents(farmId, cutoffTimestamp, dryRun)
            deletedEvents = eventsResult.deleted
            totalBatches += eventsResult.batches

            // Purge milk logs
            val milkLogsResult = purgeMilkLogs(farmId, cutoffTimestamp, dryRun)
            deletedMilkLogs = milkLogsResult.deleted
            totalBatches += milkLogsResult.batches

            // Purge repro cycles
            val reproResult = purgeReproCycles(farmId, cutoffTimestamp, dryRun)
            deletedReproCycles = reproResult.deleted
            totalBatches += reproResult.batches

            // Purge ingredients
            val ingredientsResult = purgeIngredients(farmId, cutoffTimestamp, dryRun)
            deletedIngredients = ingredientsResult.deleted
            totalBatches += ingredientsResult.batches

            // Purge stock ledger
            val stockResult = purgeStockLedger(farmId, cutoffTimestamp, dryRun)
            deletedStockLedger = stockResult.deleted
            totalBatches += stockResult.batches

            // Purge recipes
            val recipesResult = purgeRecipes(farmId, cutoffTimestamp, dryRun)
            deletedRecipes = recipesResult.deleted
            totalBatches += recipesResult.batches

            // Update sync state with last purge timestamp if not dry run
            if (!dryRun) {
                val syncState = syncStateDao.state() ?: SyncStateEntity()
                syncStateDao.upsert(syncState.copy(lastPurgeAt = System.currentTimeMillis()))
            }

            PurgeResult(
                success = true,
                message = if (dryRun) "Dry run completed" else "Purge completed",
                deletedAnimals = deletedAnimals,
                deletedEvents = deletedEvents,
                deletedMilkLogs = deletedMilkLogs,
                deletedReproCycles = deletedReproCycles,
                deletedIngredients = deletedIngredients,
                deletedStockLedger = deletedStockLedger,
                deletedRecipes = deletedRecipes,
                batchesProcessed = totalBatches
            )
        }
    }

    private suspend fun purgeAnimals(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<AnimalEntity>(
        { animalDao.getEligibleForPurge(it) },
        { animalDao.softDeleteByIds(it) },
        "farms/$farmId/animals",
        cutoffTimestamp,
        dryRun
    )

    private suspend fun purgeEvents(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<EventEntity>(
        { eventDao.getEligibleForPurge(it) },
        { eventDao.softDeleteByIds(it) },
        "farms/$farmId/events",
        cutoffTimestamp,
        dryRun
    )

    private suspend fun purgeMilkLogs(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<MilkLogEntity>(
        { milkLogDao.getEligibleForPurge(it) },
        { milkLogDao.softDeleteByIds(it) },
        "farms/$farmId/milk_logs",
        cutoffTimestamp,
        dryRun
    )

    private suspend fun purgeReproCycles(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<ReproCycleEntity>(
        { reproCycleDao.getEligibleForPurge(it) },
        { reproCycleDao.softDeleteByIds(it) },
        "farms/$farmId/repro_cycles",
        cutoffTimestamp,
        dryRun
    )

    private suspend fun purgeIngredients(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<IngredientEntity>(
        { ingredientDao.getEligibleForPurge(it) },
        { ingredientDao.softDeleteByIds(it) },
        "farms/$farmId/ingredients",
        cutoffTimestamp,
        dryRun
    )

    private suspend fun purgeStockLedger(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<StockLedgerEntity>(
        { stockLedgerDao.getEligibleForPurge(it) },
        { stockLedgerDao.softDeleteByIds(it) },
        "farms/$farmId/stock_ledger",
        cutoffTimestamp,
        dryRun
    )

    private suspend fun purgeRecipes(farmId: String, cutoffTimestamp: Long, dryRun: Boolean): PurgeBatchResult = purgeEntities<RecipeEntity>(
        { recipeDao.getEligibleForPurge(it) },
        { recipeDao.softDeleteByIds(it) },
        "farms/$farmId/recipes",
        cutoffTimestamp,
        dryRun
    )

    private inline suspend fun <reified T : SyncableEntity> purgeEntities(
        crossinline getEligible: suspend (Long) -> List<T>,
        crossinline softDelete: suspend (List<String>) -> Unit,
        collectionPath: String,
        cutoffTimestamp: Long,
        dryRun: Boolean
    ): PurgeBatchResult = withContext(Dispatchers.IO) {
        val candidates = getEligible(cutoffTimestamp)
        val allIds = candidates.map { it.id }
        var totalDeleted = 0
        var batches = 0

        for (i in allIds.indices step MAX_BATCH_SIZE) {
            val batch = allIds.subList(i, minOf(i + MAX_BATCH_SIZE, allIds.size))
            if (!dryRun) {
                softDelete(batch)
                firestore.collection(collectionPath).whereIn("id", batch).get().await()
                    .documents.forEach { it.reference.delete().await() }
            }
            totalDeleted += batch.size
            batches++
        }

        PurgeBatchResult(totalDeleted, batches)
    }

    private data class PurgeBatchResult(val deleted: Int, val batches: Int)
}