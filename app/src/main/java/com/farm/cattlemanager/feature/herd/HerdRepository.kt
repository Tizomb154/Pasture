package com.farm.cattlemanager.feature.herd

import com.farm.cattlemanager.core.database.dao.AnimalDao
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HerdRepository(private val animalDao: AnimalDao) {
    suspend fun searchActive(query: String): List<AnimalEntity> {
        return animalDao.searchActive(query.trim())
    }

    fun observeActive(): Flow<List<AnimalEntity>> {
        return animalDao.observeActive()
    }

    fun searchActiveFlow(query: String): Flow<List<AnimalEntity>> {
        return animalDao.searchActiveFlow(query.trim())
    }
}
