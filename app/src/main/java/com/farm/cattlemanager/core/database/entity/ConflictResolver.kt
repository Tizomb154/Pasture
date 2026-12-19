package com.farm.cattlemanager.core.database.entity

// Conflict resolution for sync operations
// Uses LWW (Last Write Wins) with tiebreakers: updatedAt > updatedBy > id
class ConflictResolver {

    fun <T : SyncableEntity> resolve(local: T?, remote: T): T? {
        // If local doesn't exist, take remote
        if (local == null) return remote

        // If remote is deleted, respect deletion
        if (remote.isDeleted) return remote

        // If local is deleted but remote isn't, keep remote (remote wins on conflict)
        if (local.isDeleted) return remote

        // LWW: compare updatedAt, then updatedBy, then id
        if (remote.updatedAt > local.updatedAt) {
            return remote
        } else if (remote.updatedAt < local.updatedAt) {
            return local
        } else {
            // Equal timestamps - compare updatedBy
            if (remote.updatedBy > local.updatedBy) {
                return remote
            } else if (remote.updatedBy < local.updatedBy) {
                return local
            } else {
                // Equal updatedBy - compare id
                return if (remote.id > local.id) remote else local
            }
        }
    }
}