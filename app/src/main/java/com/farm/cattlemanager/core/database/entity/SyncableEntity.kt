package com.farm.cattlemanager.core.database.entity

// Marker interface for Room entities that can be synced
// Room needs this to be in the same module for KAPT to find it
interface SyncableEntity {
    val id: String
    val updatedAt: Long
    val updatedBy: String
    val isDeleted: Boolean
}