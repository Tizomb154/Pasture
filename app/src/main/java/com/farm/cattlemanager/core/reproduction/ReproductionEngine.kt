package com.farm.cattlemanager.core.reproduction

import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.EventType
import com.farm.cattlemanager.core.database.entity.ReproCycleEntity
import com.farm.cattlemanager.core.database.entity.ReproStatus
import java.util.Calendar
import java.util.UUID

class ReproductionEngine {

    /**
     * Generates a complete event chain from AI Day 0.
     * Returns events in chronological order:
     * - AI (Day 0)
     * - Heat Check (18-24 days)
     * - Preg Check 1 (28-35 days)
     * - Preg Check 2 (35-45 days)
     * - Dry Off (220-225 days)
     * - Calving (280-285 days)
     */
    fun generateEventsFromAi(aiDate: Long, animalId: String, strawCode: String): List<EventEntity> {
        val events = mutableListOf<EventEntity>()

        // AI event on Day 0
        events.add(EventEntity(
            id = UUID.randomUUID().toString(),
            animalId = animalId,
            type = EventType.AI,
            scheduledAt = aiDate,
            notes = strawCode,
        ))

        // Heat Check: 18-24 days (use midpoint: 21 days)
        events.add(createEvent(animalId, EventType.HEAT_CHECK, addDays(aiDate, 21)))

        // Pregnancy Check 1: 28-35 days (use midpoint: 31 days)
        events.add(createEvent(animalId, EventType.PREG_CHECK, addDays(aiDate, 31)))

        // Pregnancy Check 2: 35-45 days (use midpoint: 40 days)
        events.add(createEvent(animalId, EventType.PREG_CHECK, addDays(aiDate, 40)))

        // Dry Off: 220-225 days (use midpoint: 222 days)
        events.add(createEvent(animalId, EventType.DRY_OFF, addDays(aiDate, 222)))

        // Calving: 280-285 days (use midpoint: 282 days)
        events.add(createEvent(animalId, EventType.CALVING, addDays(aiDate, 282)))

        return events
    }

    /**
     * Marks heat detected - closes the cycle as FAILED.
     * If already PREGNANT, this indicates pregnancy loss.
     */
    fun markHeatDetected(cycle: ReproCycleEntity): ReproCycleEntity {
        return cycle.copy(
            status = ReproStatus.FAILED,
            updatedAt = System.currentTimeMillis(),
        )
    }

    /**
     * Confirms pregnancy - transitions to PREGNANT with check date.
     */
    fun confirmPregnancy(cycle: ReproCycleEntity, checkDate: Long): ReproCycleEntity {
        return cycle.copy(
            status = ReproStatus.PREGNANT,
            checkDate = checkDate,
            updatedAt = System.currentTimeMillis(),
        )
    }

    private fun createEvent(animalId: String, type: EventType, scheduledAt: Long): EventEntity {
        return EventEntity(
            id = UUID.randomUUID().toString(),
            animalId = animalId,
            type = type,
            scheduledAt = scheduledAt,
        )
    }

    private fun addDays(baseDate: Long, days: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = baseDate
        cal.add(Calendar.DAY_OF_MONTH, days)
        // Normalize to start of day for consistent scheduling
        cal.set(Calendar.HOUR_OF_DAY, 9)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}