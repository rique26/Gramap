package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.domain.model.LessonCompletionPolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Break vectors: first completion, already completed lesson, stale/double finish and answer-count boundary. */
class LessonCompletionPolicyTest {
    @Test
    fun firstCompletionAwardsTenXpForEachCorrectAnswer() {
        val reward = LessonCompletionPolicy.reward("attempt-a", "attempt-a", null, correctAnswers = 3)

        assertEquals(30L, reward.xpAwarded)
        assertTrue(reward.recordsFirstCompletion)
    }

    @Test
    fun repeatingACompletedLessonAwardsNoAdditionalXp() {
        val reward = LessonCompletionPolicy.reward("attempt-b", "attempt-b", 1_000L, correctAnswers = 4)

        assertEquals(0L, reward.xpAwarded)
        assertFalse(reward.recordsFirstCompletion)
    }

    @Test
    fun finishingAnOldOrAlreadyClosedAttemptCannotAwardXp() {
        val reward = LessonCompletionPolicy.reward("current-attempt", "old-attempt", null, correctAnswers = 4)

        assertEquals(0L, reward.xpAwarded)
        assertFalse(reward.recordsFirstCompletion)
    }

    @Test
    fun zeroCorrectAnswersAwardsZeroXpAndNegativeCountsAreRejected() {
        assertEquals(0L, LessonCompletionPolicy.reward("a", "a", null, correctAnswers = 0).xpAwarded)
        assertFailsWith<IllegalArgumentException> {
            LessonCompletionPolicy.reward("a", "a", null, correctAnswers = -1)
        }
    }
}
