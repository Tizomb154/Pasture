package com.farm.cattlemanager.core.drive

import com.google.api.services.drive.model.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

interface PhotoDriveRepository {
    suspend fun uploadPhoto(photoBytes: ByteArray, fileName: String, mimeType: String, animalId: String): String
    suspend fun getPhoto(driveId: String): ByteArray?
    suspend fun deletePhoto(driveId: String): Boolean
}

class DefaultPhotoDriveRepository(
    private val driveClient: DriveClient
) : PhotoDriveRepository {

    override suspend fun uploadPhoto(photoBytes: ByteArray, fileName: String, mimeType: String, animalId: String): String = withContext(Dispatchers.IO) {
        val weekLabel = java.time.format.DateTimeFormatter.ofPattern("yyyy-'W'ww")
            .withZone(java.time.ZoneOffset.UTC)
            .format(java.time.Instant.now())
        
        val folderId = driveClient.ensureWeeklyFolder("Fotos")
        
        val metadata = File().apply {
            name = fileName
            parents = listOf(folderId)
            description = "Animal ID: $animalId"
        }
        
        val inputStream = ByteArrayInputStream(photoBytes)
        val uploadedFile = driveClient.createFile(metadata, inputStream, mimeType)
        uploadedFile.id!!
    }

    override suspend fun getPhoto(driveId: String): ByteArray? = withContext(Dispatchers.IO) {
        driveClient.downloadFile(driveId)
    }

    override suspend fun deletePhoto(driveId: String): Boolean = withContext(Dispatchers.IO) {
        driveClient.deleteFile(driveId)
    }
}