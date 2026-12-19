package com.farm.cattlemanager.feature.herd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farm.cattlemanager.core.database.dao.EventDao
import com.farm.cattlemanager.core.database.dao.MilkLogDao
import com.farm.cattlemanager.core.database.dao.ReproCycleDao
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.MilkLogEntity
import com.farm.cattlemanager.core.database.entity.ReproCycleEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import java.util.concurrent.TimeUnit

data class AnimalDetailState(
    val animal: AnimalEntity? = null,
    val recentEvents: List<EventEntity> = emptyList(),
    val recentMilkLogs: List<MilkLogEntity> = emptyList(),
    val latestReproCycle: ReproCycleEntity? = null,
    val sevenDayMilkTotal: Double = 0.0,
)

class AnimalDetailViewModel(
    private val animalRepository: HerdRepository,
    private val eventDao: EventDao,
    private val milkLogDao: MilkLogDao,
    private val reproCycleDao: ReproCycleDao,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAnimal(animalId: String) = combine(
        animalRepository.observeActive()
            .map { it.find { it.id == animalId } }
            .distinctUntilChanged(),
        eventDao.observeRecentByAnimal(animalId).distinctUntilChanged(),
        milkLogDao.observeRecentByAnimal(animalId).distinctUntilChanged(),
        reproCycleDao.observeLatestByAnimal(animalId).distinctUntilChanged(),
        // 7-day total only recomputes when milk logs change
        milkLogDao.observeRecentByAnimal(animalId)
            .flatMapLatest { logs ->
                flow { emit(milkLogDao.sumLitersSince(animalId, System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)) ?: 0.0) }
            }
            .distinctUntilChanged(),
    ) { animal: AnimalEntity?, events: List<EventEntity>, milkLogs: List<MilkLogEntity>, reproCycle: ReproCycleEntity?, sevenDayTotal: Double ->
        AnimalDetailState(
            animal = animal,
            recentEvents = events,
            recentMilkLogs = milkLogs,
            latestReproCycle = reproCycle,
            sevenDayMilkTotal = sevenDayTotal,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), AnimalDetailState())
}