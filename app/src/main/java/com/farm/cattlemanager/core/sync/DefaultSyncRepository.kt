package com.farm.cattlemanager.core.sync

import com.farm.cattlemanager.core.database.entity.*
import com.farm.cattlemanager.core.preferences.PreferencesManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface SyncRepository {
    suspend fun performSync(farmId: String): SyncResult
    suspend fun pullChanges(farmId: String, lastSyncAt: Long): PullResult
    suspend fun pushChanges(farmId: String): PushResult
}

data class SyncResult(
    val success: Boolean,
    val message: String? = null,
    val syncedEntities: Int = 0,
    val failedEntities: Int = 0,
    val pullResult: PullResult? = null,
    val pushResult: PushResult? = null,
)

data class PullResult(
    val success: Boolean,
    val message: String? = null,
    val animalsSynced: Int = 0,
    val eventsSynced: Int = 0,
    val milkLogsSynced: Int = 0,
    val reproCyclesSynced: Int = 0,
    val ingredientsSynced: Int = 0,
    val stockLedgerSynced: Int = 0,
    val recipesSynced: Int = 0,
    val newLastSyncAt: Long = 0L,
)

data class PushResult(
    val success: Boolean,
    val message: String? = null,
    val pushedCount: Int = 0,
    val failedCount: Int = 0,
)

class DefaultSyncRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val preferencesManager: PreferencesManager,
    private val farmDatabase: com.farm.cattlemanager.core.database.FarmDatabase
) : SyncRepository {

    private val animalDao = farmDatabase.animalDao()
    private val eventDao = farmDatabase.eventDao()
    private val milkLogDao = farmDatabase.milkLogDao()
    private val reproCycleDao = farmDatabase.reproCycleDao()
    private val ingredientDao = farmDatabase.ingredientDao()
    private val stockLedgerDao = farmDatabase.stockLedgerDao()
    private val recipeDao = farmDatabase.recipeDao()
    private val syncStateDao = farmDatabase.syncStateDao()

    private val conflictResolver = ConflictResolver()

    override suspend fun performSync(farmId: String): SyncResult {
        val lastSyncAt = preferencesManager.getLastSyncTimestampBlocking()
        
        val pullResult = pullChanges(farmId, lastSyncAt)
        if (!pullResult.success) {
            return SyncResult(
                success = false,
                message = "Pull failed: ${pullResult.message}",
                pullResult = pullResult
            )
        }

        val pushResult = pushChanges(farmId)
        if (!pushResult.success) {
            return SyncResult(
                success = false,
                message = "Push failed: ${pushResult.message}",
                pullResult = pullResult,
                pushResult = pushResult
            )
        }

        // Update watermark only if both pull and push succeeded
        if (pullResult.newLastSyncAt > 0) {
            preferencesManager.setLastSyncTimestamp(pullResult.newLastSyncAt)
        }

        val totalSynced = pullResult.animalsSynced + pullResult.eventsSynced + 
            pullResult.milkLogsSynced + pullResult.reproCyclesSynced +
            pullResult.ingredientsSynced + pullResult.stockLedgerSynced + 
            pullResult.recipesSynced + pushResult.pushedCount

        return SyncResult(
            success = true,
            message = "Synced $totalSynced entities",
            syncedEntities = totalSynced,
            failedEntities = pushResult.failedCount,
            pullResult = pullResult,
            pushResult = pushResult
        )
    }

    override suspend fun pullChanges(farmId: String, lastSyncAt: Long): PullResult {
        var totalSynced = 0
        var newLastSyncAt = lastSyncAt

        // Pull animals
        val animalsResult = pullAnimals(farmId, lastSyncAt)
        totalSynced += animalsResult.count
        if (animalsResult.newWatermark > newLastSyncAt) newLastSyncAt = animalsResult.newWatermark

        // Pull events
        val eventsResult = pullEvents(farmId, lastSyncAt)
        totalSynced += eventsResult.count
        if (eventsResult.newWatermark > newLastSyncAt) newLastSyncAt = eventsResult.newWatermark

        // Pull milk logs
        val milkLogsResult = pullMilkLogs(farmId, lastSyncAt)
        totalSynced += milkLogsResult.count
        if (milkLogsResult.newWatermark > newLastSyncAt) newLastSyncAt = milkLogsResult.newWatermark

        // Pull repro cycles
        val reproResult = pullReproCycles(farmId, lastSyncAt)
        totalSynced += reproResult.count
        if (reproResult.newWatermark > newLastSyncAt) newLastSyncAt = reproResult.newWatermark

        // Pull ingredients
        val ingredientsResult = pullIngredients(farmId, lastSyncAt)
        totalSynced += ingredientsResult.count
        if (ingredientsResult.newWatermark > newLastSyncAt) newLastSyncAt = ingredientsResult.newWatermark

        // Pull stock ledger (append-only)
        val stockResult = pullStockLedger(farmId, lastSyncAt)
        totalSynced += stockResult.count
        if (stockResult.newWatermark > newLastSyncAt) newLastSyncAt = stockResult.newWatermark

        // Pull recipes
        val recipesResult = pullRecipes(farmId, lastSyncAt)
        totalSynced += recipesResult.count
        if (recipesResult.newWatermark > newLastSyncAt) newLastSyncAt = recipesResult.newWatermark

        return PullResult(
            success = true,
            message = "Pulled $totalSynced entities",
            animalsSynced = animalsResult.count,
            eventsSynced = eventsResult.count,
            milkLogsSynced = milkLogsResult.count,
            reproCyclesSynced = reproResult.count,
            ingredientsSynced = ingredientsResult.count,
            stockLedgerSynced = stockResult.count,
            recipesSynced = recipesResult.count,
            newLastSyncAt = newLastSyncAt
        )
    }

    private suspend fun pullAnimals(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/animals")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = AnimalEntity(
                id = doc.id,
                earTag = data["earTag"] as? String ?: "",
                nickname = data["nickname"] as? String ?: "",
                category = data["category"] as? String ?: "",
                lot = data["lot"] as? String ?: "",
                status = data["status"] as? String ?: "ACTIVE",
                photoDriveId = data["photoDriveId"] as? String,
                photoUpdatedAt = data["photoUpdatedAt"] as? Long,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            val local = animalDao.getById(remote.id)
            val resolved = conflictResolver.resolve(local, remote)
            
            if (resolved != null) {
                animalDao.upsert(resolved)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    private suspend fun pullEvents(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/events")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = EventEntity(
                id = doc.id,
                animalId = data["animalId"] as? String ?: "",
                type = EventType.valueOf(data["type"] as? String ?: "AI"),
                scheduledAt = data["scheduledAt"] as? Long ?: 0L,
                completedAt = data["completedAt"] as? Long,
                notes = data["notes"] as? String,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            val local = eventDao.getById(remote.id)
            val resolved = conflictResolver.resolve(local, remote)
            
            if (resolved != null) {
                eventDao.upsert(resolved)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    private suspend fun pullMilkLogs(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/milk_logs")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = MilkLogEntity(
                id = doc.id,
                animalId = data["animalId"] as? String,
                date = data["date"] as? Long ?: 0L,
                shift = Shift.valueOf(data["shift"] as? String ?: "AM"),
                liters = data["liters"] as? Double ?: 0.0,
                withdrawalFlag = data["withdrawalFlag"] as? Boolean ?: false,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            val local = milkLogDao.getById(remote.id)
            val resolved = conflictResolver.resolve(local, remote)
            
            if (resolved != null) {
                milkLogDao.upsert(resolved)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    private suspend fun pullReproCycles(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/repro_cycles")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = ReproCycleEntity(
                id = doc.id,
                animalId = data["animalId"] as? String ?: "",
                aiDate = data["aiDate"] as? Long ?: 0L,
                strawCode = data["strawCode"] as? String ?: "",
                status = ReproStatus.valueOf(data["status"] as? String ?: "OPEN"),
                checkDate = data["checkDate"] as? Long,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            val local = reproCycleDao.getById(remote.id)
            val resolved = conflictResolver.resolve(local, remote)
            
            if (resolved != null) {
                reproCycleDao.upsert(resolved)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    private suspend fun pullIngredients(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/ingredients")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = IngredientEntity(
                id = doc.id,
                name = data["name"] as? String ?: "",
                unit = data["unit"] as? String ?: "",
                unitCost = data["unitCost"] as? Double ?: 0.0,
                cachedStock = data["cachedStock"] as? Double ?: 0.0,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            val local = ingredientDao.getById(remote.id)
            val resolved = conflictResolver.resolve(local, remote)
            
            if (resolved != null) {
                ingredientDao.upsert(resolved)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    private suspend fun pullStockLedger(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/stock_ledger")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = StockLedgerEntity(
                id = doc.id,
                ingredientId = data["ingredientId"] as? String ?: "",
                delta = data["delta"] as? Double ?: 0.0,
                reason = data["reason"] as? String ?: "",
                refId = data["refId"] as? String,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            // Stock ledger is append-only - only insert if not exists
            val local = stockLedgerDao.getById(remote.id)
            if (local == null) {
                stockLedgerDao.upsert(remote)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    private suspend fun pullRecipes(farmId: String, lastSyncAt: Long): PullEntityResult {
        val snapshot = firestore.collection("farms/$farmId/recipes")
            .whereGreaterThan("updatedAt", lastSyncAt)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .get()
            .await()

        var count = 0
        var newWatermark = lastSyncAt

        for (doc in snapshot.documents) {
            val data = doc.data
                ?: continue
            val remote = RecipeEntity(
                id = doc.id,
                name = data["name"] as? String ?: "",
                itemsJson = data["itemsJson"] as? String ?: "[]",
                totalCost = data["totalCost"] as? Double ?: 0.0,
                targetLotOrAnimal = data["targetLotOrAnimal"] as? String,
                updatedAt = data["updatedAt"] as? Long ?: 0L,
                updatedBy = data["updatedBy"] as? String ?: "",
                isDeleted = data["isDeleted"] as? Boolean ?: false
            )

            val local = recipeDao.getById(remote.id)
            val resolved = conflictResolver.resolve(local, remote)
            
            if (resolved != null) {
                recipeDao.upsert(resolved)
                count++
            }
            
            if (remote.updatedAt > newWatermark) newWatermark = remote.updatedAt
        }

        return PullEntityResult(count, newWatermark)
    }

    override suspend fun pushChanges(farmId: String): PushResult {
        var pushedCount = 0
        var failedCount = 0

        // Get local changes (entities with updatedAt > lastSyncAt or isDeleted = true)
        val lastSyncAt = preferencesManager.getLastSyncTimestampBlocking()

        // Push animals
        val animalsResult = pushAnimals(farmId, lastSyncAt)
        pushedCount += animalsResult.pushed
        failedCount += animalsResult.failed

        // Push events
        val eventsResult = pushEvents(farmId, lastSyncAt)
        pushedCount += eventsResult.pushed
        failedCount += eventsResult.failed

        // Push milk logs
        val milkLogsResult = pushMilkLogs(farmId, lastSyncAt)
        pushedCount += milkLogsResult.pushed
        failedCount += milkLogsResult.failed

        // Push repro cycles
        val reproResult = pushReproCycles(farmId, lastSyncAt)
        pushedCount += reproResult.pushed
        failedCount += reproResult.failed

        // Push ingredients
        val ingredientsResult = pushIngredients(farmId, lastSyncAt)
        pushedCount += ingredientsResult.pushed
        failedCount += ingredientsResult.failed

        // Push stock ledger
        val stockResult = pushStockLedger(farmId, lastSyncAt)
        pushedCount += stockResult.pushed
        failedCount += stockResult.failed

        // Push recipes
        val recipesResult = pushRecipes(farmId, lastSyncAt)
        pushedCount += recipesResult.pushed
        failedCount += recipesResult.failed

        return PushResult(
            success = failedCount == 0,
            message = "Pushed $pushedCount entities, $failedCount failed",
            pushedCount = pushedCount,
            failedCount = failedCount
        )
    }

    private suspend fun pushAnimals(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = animalDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/animals").document(entity.id)
                val data = mapOf(
                    "earTag" to entity.earTag,
                    "nickname" to entity.nickname,
                    "category" to entity.category,
                    "lot" to entity.lot,
                    "status" to entity.status,
                    "photoDriveId" to entity.photoDriveId,
                    "photoUpdatedAt" to entity.photoUpdatedAt,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private suspend fun pushEvents(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = eventDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/events").document(entity.id)
                val data = mapOf(
                    "animalId" to entity.animalId,
                    "type" to entity.type.name,
                    "scheduledAt" to entity.scheduledAt,
                    "completedAt" to entity.completedAt,
                    "notes" to entity.notes,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private suspend fun pushMilkLogs(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = milkLogDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/milk_logs").document(entity.id)
                val data = mapOf(
                    "animalId" to entity.animalId,
                    "date" to entity.date,
                    "shift" to entity.shift.name,
                    "liters" to entity.liters,
                    "withdrawalFlag" to entity.withdrawalFlag,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private suspend fun pushReproCycles(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = reproCycleDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/repro_cycles").document(entity.id)
                val data = mapOf(
                    "animalId" to entity.animalId,
                    "aiDate" to entity.aiDate,
                    "strawCode" to entity.strawCode,
                    "status" to entity.status.name,
                    "checkDate" to entity.checkDate,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private suspend fun pushIngredients(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = ingredientDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/ingredients").document(entity.id)
                val data = mapOf(
                    "name" to entity.name,
                    "unit" to entity.unit,
                    "unitCost" to entity.unitCost,
                    "cachedStock" to entity.cachedStock,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private suspend fun pushStockLedger(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = stockLedgerDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/stock_ledger").document(entity.id)
                val data = mapOf(
                    "ingredientId" to entity.ingredientId,
                    "delta" to entity.delta,
                    "reason" to entity.reason,
                    "refId" to entity.refId,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private suspend fun pushRecipes(farmId: String, lastSyncAt: Long): PushEntityResult {
        val changes = recipeDao.getPendingSync(lastSyncAt)
        var pushed = 0
        var failed = 0

        for (entity in changes) {
            try {
                val docRef = firestore.collection("farms/$farmId/recipes").document(entity.id)
                val data = mapOf(
                    "name" to entity.name,
                    "itemsJson" to entity.itemsJson,
                    "totalCost" to entity.totalCost,
                    "targetLotOrAnimal" to entity.targetLotOrAnimal,
                    "updatedAt" to entity.updatedAt,
                    "updatedBy" to entity.updatedBy,
                    "isDeleted" to entity.isDeleted
                )
                docRef.set(data).await()
                pushed++
            } catch (e: Exception) {
                failed++
            }
        }

        return PushEntityResult(pushed, failed)
    }

    private data class PullEntityResult(val count: Int, val newWatermark: Long)
    private data class PushEntityResult(val pushed: Int, val failed: Int)
}