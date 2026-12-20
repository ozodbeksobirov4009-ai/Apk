package com.example

import com.example.domain.DisciplineLevel
import com.example.domain.ScoringEngine
import com.example.domain.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoringEngineTest {

    @Test
    fun onTimeCompletionAwardsBasePoints() {
        val result = ScoringEngine.evaluateCompletion(
            startMinutes = 7 * 60 + 30,
            endMinutes = 7 * 60 + 30,
            basePoints = 10,
            currentMinutesOfDay = 7 * 60 + 28
        )
        assertEquals(TaskStatus.COMPLETED_ON_TIME, result.status)
        assertEquals(10, result.pointsEarned)
        assertEquals(0, result.penaltyPoints)
    }

    @Test
    fun rangeTaskCompletedWithinWindowIsOnTime() {
        val result = ScoringEngine.evaluateCompletion(
            startMinutes = 8 * 60 + 45,
            endMinutes = 11 * 60 + 30,
            basePoints = 10,
            currentMinutesOfDay = 10 * 60 + 15
        )
        assertEquals(TaskStatus.COMPLETED_ON_TIME, result.status)
        assertEquals(10, result.pointsEarned)
    }

    @Test
    fun delayPenaltiesMatchRules() {
        assertEquals(5, ScoringEngine.penaltyForDelayMinutes(3))
        assertEquals(10, ScoringEngine.penaltyForDelayMinutes(12))
        assertEquals(20, ScoringEngine.penaltyForDelayMinutes(25))
        assertEquals(30, ScoringEngine.penaltyForDelayMinutes(40))
    }

    @Test
    fun levelsMatchPointThresholds() {
        assertEquals(DisciplineLevel.BEGINNER, ScoringEngine.getLevelForPoints(0))
        assertEquals(DisciplineLevel.DISCIPLINED, ScoringEngine.getLevelForPoints(500))
        assertEquals(DisciplineLevel.IRON_WILLED, ScoringEngine.getLevelForPoints(1500))
        assertEquals(DisciplineLevel.CHAMPION, ScoringEngine.getLevelForPoints(3000))
        assertEquals(DisciplineLevel.LEGENDARY, ScoringEngine.getLevelForPoints(5200))
    }
}
