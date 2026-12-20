package com.example.domain

data class CompletionResult(
    val status: TaskStatus,
    val delayMinutes: Int,
    val pointsEarned: Int,
    val penaltyPoints: Int,
    val netDelta: Int
)

object ScoringEngine {

    const val DAILY_ALL_TASKS_BONUS = 50
    const val WEEKLY_100_BONUS = 150
    const val MONTHLY_90_BONUS = 500
    const val SKIP_PENALTY = 30

    /**
     * Evaluates task completion relative to its scheduled deadline.
     * - If the task has a duration (endMinutes > startMinutes), completing at or before endMinutes is ON TIME.
     * - If the task is a point milestone (endMinutes == startMinutes), completing at or before startMinutes is ON TIME.
     * - Delay penalties:
     *   1..5 min   -> -5 ball
     *   6..15 min  -> -10 ball
     *   16..30 min -> -20 ball
     *   30+ min    -> -30 ball
     */
    fun evaluateCompletion(
        startMinutes: Int,
        endMinutes: Int,
        basePoints: Int,
        currentMinutesOfDay: Int
    ): CompletionResult {
        val deadline = if (endMinutes > startMinutes) endMinutes else startMinutes
        val delay = (currentMinutesOfDay - deadline).coerceAtLeast(0)

        return if (delay == 0) {
            CompletionResult(
                status = TaskStatus.COMPLETED_ON_TIME,
                delayMinutes = 0,
                pointsEarned = basePoints,
                penaltyPoints = 0,
                netDelta = basePoints
            )
        } else {
            val penalty = penaltyForDelayMinutes(delay)
            CompletionResult(
                status = TaskStatus.COMPLETED_LATE,
                delayMinutes = delay,
                pointsEarned = 0,
                penaltyPoints = penalty,
                netDelta = -penalty
            )
        }
    }

    fun penaltyForDelayMinutes(delayMinutes: Int): Int {
        return when {
            delayMinutes <= 0 -> 0
            delayMinutes in 1..5 -> 5
            delayMinutes in 6..15 -> 10
            delayMinutes in 16..30 -> 20
            else -> 30
        }
    }

    fun evaluateSkip(): CompletionResult {
        return CompletionResult(
            status = TaskStatus.SKIPPED,
            delayMinutes = 31,
            pointsEarned = 0,
            penaltyPoints = SKIP_PENALTY,
            netDelta = -SKIP_PENALTY
        )
    }

    fun getLevelForPoints(totalPoints: Int): DisciplineLevel {
        val safePoints = totalPoints.coerceAtLeast(0)
        return when {
            safePoints >= 5000 -> DisciplineLevel.LEGENDARY
            safePoints >= 3000 -> DisciplineLevel.CHAMPION
            safePoints >= 1500 -> DisciplineLevel.IRON_WILLED
            safePoints >= 500 -> DisciplineLevel.DISCIPLINED
            else -> DisciplineLevel.BEGINNER
        }
    }

    fun levelProgressFraction(totalPoints: Int): Float {
        val level = getLevelForPoints(totalPoints)
        val next = level.nextLevelPoints ?: return 1f
        val range = (next - level.minPoints).coerceAtLeast(1)
        val progress = (totalPoints.coerceAtLeast(0) - level.minPoints).coerceIn(0, range)
        return progress.toFloat() / range.toFloat()
    }
}
