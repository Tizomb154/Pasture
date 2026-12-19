package com.farm.cattlemanager.core.drive

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import com.google.api.services.drive.model.FileList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

interface DriveClient {
    suspend fun ensureRootFolder(): String
    suspend fun ensureWeeklyFolder(weekLabel: String): String
    suspend fun createFile(metadata: File, mediaContent: java.io.InputStream, mimeType: String): File
    suspend fun listFilesInFolder(folderId: String): List<File>
    suspend fun getFile(fileId: String): File?
    suspend fun downloadFile(fileId: String): ByteArray?
    suspend fun deleteFile(fileId: String): Boolean
}

class DefaultDriveClient(
    private val credentials: GoogleCredential,
    private val applicationName: String = "BovineLivestockManager"
) : DriveClient {

    private val driveService: Drive = Drive.Builder(
        NetHttpTransport(),
        GsonFactory(),
        credentials
    ).setApplicationName(applicationName).build()

    override suspend fun ensureRootFolder(): String = withContext(Dispatchers.IO) {
        val query = "name = 'GestorGanado' and mimeType = 'application/vnd.google-apps.folder' and trashed = false"
        val fileList: FileList = driveService.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id, name)")
            .execute()

        val existing = fileList.files ?: emptyList()

        if (existing.isNotEmpty()) {
            existing.first().id!!
        } else {
            // Create root folder
            val folder = File().apply {
                name = "GestorGanado"
                mimeType = "application/vnd.google-apps.folder"
            }
            driveService.files().create(folder).setFields("id").execute().id!!
        }
    }

    override suspend fun ensureWeeklyFolder(weekLabel: String): String = withContext(Dispatchers.IO) {
        val rootId = ensureRootFolder()
        val query = "name = '$weekLabel' and '$rootId' in parents and mimeType = 'application/vnd.google-apps.folder' and trashed = false"
        val fileList: FileList = driveService.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id, name)")
            .execute()

        val existing = fileList.files ?: emptyList()

        if (existing.isNotEmpty()) {
            existing.first().id!!
        } else {
            // Create weekly folder
            val folder = File().apply {
                name = weekLabel
                mimeType = "application/vnd.google-apps.folder"
                parents = listOf(rootId)
            }
            driveService.files().create(folder).setFields("id").execute().id!!
        }
    }

    override suspend fun createFile(metadata: File, mediaContent: java.io.InputStream, mimeType: String): File = withContext(Dispatchers.IO) {
        val mediaContentWrapper = com.google.api.client.http.InputStreamContent(mimeType, mediaContent)
        driveService.files().create(metadata, mediaContentWrapper)
            .setFields("id, name, size, createdTime, modifiedTime, parents")
            .execute()
    }

    override suspend fun listFilesInFolder(folderId: String): List<File> = withContext(Dispatchers.IO) {
        val query = "'$folderId' in parents and trashed = false"
        val fileList: FileList = driveService.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id, name, mimeType, size, createdTime, modifiedTime, parents)")
            .execute()

        fileList.files ?: emptyList()
    }

    override suspend fun getFile(fileId: String): File? = withContext(Dispatchers.IO) {
        try {
            driveService.files().get(fileId).setFields("id, name, mimeType, size, createdTime, modifiedTime, parents").execute()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun downloadFile(fileId: String): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val outputStream = ByteArrayOutputStream()
            driveService.files().get(fileId)
                .executeMediaAndDownloadTo(outputStream)
            outputStream.toByteArray()
        } catch (e: IOException) {
            null
        }
    }

    override suspend fun deleteFile(fileId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            driveService.files().delete(fileId).execute()
            true
        } catch (e: Exception) {
            false
        }
    }
}