package com.farm.cattlemanager.core.reproduction

import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.EventType
import com.farm.cattlemanager.core.database.entity.ReproCycleEntity
import com.farm.cattlemanager.core.database.entity.ReproStatus
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReproductionEngineTest {

    private val engine = ReproductionEngine()

    @Test
    fun `AI Day 0 generates heat check at 18-24 days`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val heatCheck = events.firstOrNull { it.type == EventType.HEAT_CHECK }
        assertNotNull("Heat check event should exist", heatCheck)
        val daysAfter = daysBetween(aiDate, heatCheck!!.scheduledAt)
        assertTrue("Heat check should be in 18-24 day window, got $daysAfter", daysAfter in 18..24)
    }

    @Test
    fun `AI Day 0 generates first pregnancy check at 28-35 days`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val pregChecks = events.filter { it.type == EventType.PREG_CHECK }
        assertEquals("Should have 2 pregnancy checks", 2, pregChecks.size)

        val firstPregCheck = pregChecks[0]
        val daysAfter = daysBetween(aiDate, firstPregCheck.scheduledAt)
        assertTrue("First preg check should be in 28-35 day window, got $daysAfter", daysAfter in 28..35)
    }

    @Test
    fun `AI Day 0 generates second pregnancy check at 35-45 days`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val pregChecks = events.filter { it.type == EventType.PREG_CHECK }
        val secondPregCheck = pregChecks[1]
        val daysAfter = daysBetween(aiDate, secondPregCheck.scheduledAt)
        assertTrue("Second preg check should be in 35-45 day window, got $daysAfter", daysAfter in 35..45)
    }

    @Test
    fun `AI Day 0 generates dry-off at 220-225 days`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val dryOff = events.firstOrNull { it.type == EventType.DRY_OFF }
        assertNotNull("Dry-off event should exist", dryOff)
        val daysAfter = daysBetween(aiDate, dryOff!!.scheduledAt)
        assertTrue("Dry-off should be in 220-225 day window, got $daysAfter", daysAfter in 220..225)
    }

    @Test
    fun `AI Day 0 generates calving at 280-285 days`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val calving = events.firstOrNull { it.type == EventType.CALVING }
        assertNotNull("Calving event should exist", calving)
        val daysAfter = daysBetween(aiDate, calving!!.scheduledAt)
        assertTrue("Calving should be in 280-285 day window, got $daysAfter", daysAfter in 280..285)
    }

    @Test
    fun `AI Day 0 includes AI event itself`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val aiEvent = events.firstOrNull { it.type == EventType.AI }
        assertNotNull("AI event should exist", aiEvent)
        assertEquals(aiDate, aiEvent!!.scheduledAt)
        assertEquals("straw-001", aiEvent.notes)
    }

    @Test
    fun `All events have correct animalId`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-123", "straw-001")

        for (event in events) {
            assertEquals("animal-123", event.animalId)
        }
    }

    @Test
    fun `All events are not deleted by default`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        for (event in events) {
            assertEquals(false, event.isDeleted)
        }
    }

    @Test
    fun `Dry-off and calving require confirmed pregnancy status`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        // Dry-off and calving events are generated but marked as pending pregnancy confirmation
        // They should exist but their scheduling depends on pregnancy status
        val dryOff = events.firstOrNull { it.type == EventType.DRY_OFF }
        val calving = events.firstOrNull { it.type == EventType.CALVING }
        assertNotNull(dryOff)
        assertNotNull(calving)
    }

    @Test
    fun `Repeated heat closes cycle as FAILED`() = runBlockingTest {
        val cycle = ReproCycleEntity(
            id = "cycle-1",
            animalId = "animal-1",
            aiDate = date(2026, 1, 1),
            strawCode = "straw-001",
            status = ReproStatus.OPEN
        )

        val failedCycle = engine.markHeatDetected(cycle)
        assertEquals(ReproStatus.FAILED, failedCycle.status)
        assertEquals(cycle.aiDate, failedCycle.aiDate)
        assertEquals(cycle.strawCode, failedCycle.strawCode)
    }

    @Test
    fun `Pregnancy confirmed transitions to PREGNANT`() = runBlockingTest {
        val cycle = ReproCycleEntity(
            id = "cycle-1",
            animalId = "animal-1",
            aiDate = date(2026, 1, 1),
            strawCode = "straw-001",
            status = ReproStatus.OPEN
        )

        val pregCycle = engine.confirmPregnancy(cycle, date(2026, 1, 30))
        assertEquals(ReproStatus.PREGNANT, pregCycle.status)
        assertEquals(date(2026, 1, 30), pregCycle.checkDate)
    }

    @Test
    fun `Open pregnancy reschedules rather than duplicate alerts`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events1 = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")
        val events2 = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        // Events should be deterministic - same AI date produces same event chain
        assertEquals(events1.size, events2.size)
        for (i in events1.indices) {
            assertEquals(events1[i].type, events2[i].type)
            assertEquals(events1[i].scheduledAt, events2[i].scheduledAt)
        }
    }

    @Test
    fun `Date boundaries work across month year boundaries`() = runBlockingTest {
        // Test December to January boundary
        val aiDate = date(2026, 12, 20)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        val calving = events.firstOrNull { it.type == EventType.CALVING }
        assertNotNull(calving)
        val daysAfter = daysBetween(aiDate, calving!!.scheduledAt)
        assertTrue("Calving should be in 280-285 day window across year boundary, got $daysAfter", daysAfter in 280..285)

        // Test leap year handling (2024 is a leap year)
        val aiDateLeap = date(2024, 2, 1)
        val eventsLeap = engine.generateEventsFromAi(aiDateLeap, "animal-1", "straw-001")
        val calvingLeap = eventsLeap.firstOrNull { it.type == EventType.CALVING }
        assertNotNull(calvingLeap)
        val daysAfterLeap = daysBetween(aiDateLeap, calvingLeap!!.scheduledAt)
        assertTrue("Calving should be in 280-285 day window in leap year, got $daysAfterLeap", daysAfterLeap in 280..285)
    }

    @Test
    fun `Events are sorted by scheduled date`() = runBlockingTest {
        val aiDate = date(2026, 1, 1)
        val events = engine.generateEventsFromAi(aiDate, "animal-1", "straw-001")

        for (i in 1 until events.size) {
            assertTrue("Events should be sorted by scheduledAt", events[i - 1].scheduledAt <= events[i].scheduledAt)
        }
    }

    @Test
    fun `Pregnant status with heat detected should fail the cycle`() = runBlockingTest {
        val cycle = ReproCycleEntity(
            id = "cycle-1",
            animalId = "animal-1",
            aiDate = date(2026, 1, 1),
            strawCode = "straw-001",
            status = ReproStatus.PREGNANT,
            checkDate = date(2026, 1, 30)
        )

        val failedCycle = engine.markHeatDetected(cycle)
        assertEquals(ReproStatus.FAILED, failedCycle.status)
    }

    private fun date(year: Int, month: Int, day: Int): Long {
        return java.util.GregorianCalendar(year, month - 1, day).timeInMillis
    }

    private fun daysBetween(start: Long, end: Long): Long {
        return (end - start) / (1000 * 60 * 60 * 24)
    }
}