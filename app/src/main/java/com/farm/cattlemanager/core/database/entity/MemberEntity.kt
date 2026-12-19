package com.farm.cattlemanager.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val role: MemberRole,
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedBy: String = "",
    val isDeleted: Boolean = false,
)
