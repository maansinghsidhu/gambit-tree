package com.northfield.gambittree.domain

import kotlin.math.max
import kotlin.math.roundToInt

data class Sm2State(
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val lastReviewedAtMs: Long = 0L,
    val nextReviewAtMs: Long = 0L,
    val correctCount: Int = 0,
    val attemptCount: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (attemptCount <= 0) 0 else ((correctCount * 100.0) / attemptCount).roundToInt()
}

object Sm2Scheduler {
    private const val DAY_MS = 86_400_000L
    private const val MIN_EASE = 1.3

    fun gradeReview(current: Sm2State, quality: Int, nowMs: Long): Sm2State {
        val q = quality.coerceIn(0, 5)
        val passed = q >= 3

        val nextReps: Int
        val nextInterval: Int
        if (!passed) {
            nextReps = 0
            nextInterval = 1
        } else {
            nextReps = current.repetitions + 1
            nextInterval = when (nextReps) {
                1 -> 1
                2 -> 6
                else -> max(1, (current.intervalDays * current.easeFactor).roundToInt())
            }
        }

        val delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        val nextEase = max(MIN_EASE, current.easeFactor + delta)
        val nextDue = nowMs + nextInterval * DAY_MS

        return Sm2State(
            repetitions = nextReps,
            intervalDays = nextInterval,
            easeFactor = nextEase,
            lastReviewedAtMs = nowMs,
            nextReviewAtMs = nextDue,
            correctCount = current.correctCount + if (passed) 1 else 0,
            attemptCount = current.attemptCount + 1,
        )
    }

    fun isDue(state: Sm2State, nowMs: Long): Boolean =
        state.nextReviewAtMs <= nowMs
}
