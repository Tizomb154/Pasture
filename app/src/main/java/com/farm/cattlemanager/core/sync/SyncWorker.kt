package com.farm.cattlemanager.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.farm.cattlemanager.core.preferences.PreferencesManager
import com.farm.cattlemanager.core.sync.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.firstOrNull

class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val syncRepository: SyncRepository,
    private val preferencesManager: PreferencesManager,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        preferencesManager.setSyncStatus("syncing")

        try {
            // Get farmId from preferences or input data
            val farmId = inputData.getString("farmId")
                ?: preferencesManager.farmId.firstOrNull()
                ?: return@withContext Result.failure()

            val result = syncRepository.performSync(farmId)

            if (result.success) {
                preferencesManager.setLastSyncTimestamp(System.currentTimeMillis())
                preferencesManager.setSyncStatus("success")
                return@withContext Result.success()
            } else {
                preferencesManager.setSyncStatus("failed")
                return@withContext Result.retry()
            }
        } catch (e: Exception) {
            preferencesManager.setSyncStatus("failed")
            return@withContext Result.retry()
        }
    }

    companion object {
        fun createSyncWork(farmId: String): androidx.work.WorkRequest {
            return androidx.work.OneTimeWorkRequest.Builder(SyncWorker::class.java)
                .setInputData(androidx.work.Data.Builder().putString("farmId", farmId).build())
                .build()
        }
    }
}