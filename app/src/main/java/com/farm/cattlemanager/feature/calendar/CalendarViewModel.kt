package com.farm.cattlemanager.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farm.cattlemanager.core.database.dao.EventDao
import com.farm.cattlemanager.core.database.entity.EventEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class CalendarState(
    val overdueEvents: List<EventEntity> = emptyList(),
    val todayEvents: List<EventEntity> = emptyList(),
    val upcomingEvents: List<EventEntity> = emptyList(),
    val isLoading: Boolean = false,
)

class CalendarViewModel(
    private val eventDao: EventDao,
) : ViewModel() {

    private val now = System.currentTimeMillis()
    private val startOfToday = startOfDay(now)
    private val endOfToday = endOfDay(now)

    val state = combine(
        eventDao.observeOverdue(now),
        eventDao.observeToday(startOfToday, endOfToday),
        eventDao.observeUpcoming(endOfToday),
    ) { overdue, today, upcoming ->
        CalendarState(
            overdueEvents = overdue,
            todayEvents = today,
            upcomingEvents = upcoming,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = CalendarState(),
    )

    fun onEventCompleted(event: EventEntity) {
        viewModelScope.launch {
            eventDao.insertAll(event.copy(
                completedAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
            ))
        }
    }

    companion object {
        private fun startOfDay(timestamp: Long): Long {
            val cal = Calendar.getInstance(TimeZone.getDefault())
            cal.timeInMillis = timestamp
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        private fun endOfDay(timestamp: Long): Long {
            val cal = Calendar.getInstance(TimeZone.getDefault())
            cal.timeInMillis = timestamp
            cal.set(Calendar.HOUR_OF_DAY, 23)
            cal.set(Calendar.MINUTE, 59)
            cal.set(Calendar.SECOND, 59)
            cal.set(Calendar.MILLISECOND, 999)
            return cal.timeInMillis
        }
    }
}