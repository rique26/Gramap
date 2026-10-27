package com.rique.gramap.core.data.local.database

import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceOrigin
import com.rique.gramap.core.data.local.database.entity.ReviewItemEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Break vectors: repeated event, reincidence after mastery, key changes, and preservation of the
 * original creation time while resetting the schedule.
 */
class ReviewItemErrorPolicyTest {
    @Test
    fun repeatedErrorKeepsTwoOccurrencesAndReopensOneReviewItem() {
        val first = ReviewItemErrorPolicy.apply(
            existing = null,
            occurrence = occurrence(id = 1, at = 1_000L),
            fixedReviewQuestionId = "revisao-crase-01",
            firstDueAtEpochMillis = 86_401_000L,
        )
        val masteredItem = first.reviewItem.copy(
            id = 12L,
            intervalIndex = 3,
            consecutiveCorrect = 3,
            isActive = false,
            dueAtEpochMillis = 10_000_000L,
        )
        val repeated = ReviewItemErrorPolicy.apply(
            existing = masteredItem,
            occurrence = occurrence(id = 2, at = 2_000L),
            fixedReviewQuestionId = "revisao-crase-01",
            firstDueAtEpochMillis = 86_402_000L,
        )

        val occurrenceHistory = listOf(first.occurrence, repeated.occurrence)
        val uniqueReviewItems = listOf(first.reviewItem, repeated.reviewItem).associateBy {
            it.topicId to it.fixedReviewQuestionId
        }

        assertEquals(2, occurrenceHistory.size)
        assertEquals(listOf(1L, 2L), occurrenceHistory.map { it.id })
        assertFalse(repeated.insertsReviewItem)
        assertEquals(1, uniqueReviewItems.size)
        val reopened = uniqueReviewItems.getValue("crase" to "revisao-crase-01")
        assertEquals(12L, reopened.id)
        assertEquals(1_000L, reopened.createdAtEpochMillis)
        assertEquals(86_402_000L, reopened.dueAtEpochMillis)
        assertEquals(0, reopened.intervalIndex)
        assertEquals(0, reopened.consecutiveCorrect)
        assertTrue(reopened.isActive)
        assertEquals(2_000L, reopened.updatedAtEpochMillis)
    }

    @Test
    fun textCorrectionOccurrenceMustUseItsFixedReviewQuestionId() {
        assertFailsWith<IllegalArgumentException> {
            ReviewItemErrorPolicy.apply(
                existing = null,
                occurrence = occurrence(id = 1, at = 1_000L).copy(questionId = "id-derivado-do-texto"),
                fixedReviewQuestionId = "revisao-crase-01",
                firstDueAtEpochMillis = 86_401_000L,
            )
        }
    }

    @Test
    fun aRecurrentReviewErrorReopensTheSameFixedQuestionWithoutChangingItsKey() {
        val mastered = ReviewItemEntity(
            id = 12L,
            topicId = "crase",
            fixedReviewQuestionId = "revisao-crase-01",
            dueAtEpochMillis = 9_000L,
            intervalIndex = 4,
            consecutiveCorrect = 4,
            isActive = false,
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 9_000L,
        )
        val recurringOccurrence = occurrence(id = 3, at = 10_000L).copy(
            origin = ErrorOccurrenceOrigin.REVIEW,
            questionId = "revisao-crase-01",
        )

        val transition = ReviewItemErrorPolicy.apply(
            existing = mastered,
            occurrence = recurringOccurrence,
            fixedReviewQuestionId = "revisao-crase-01",
            firstDueAtEpochMillis = 96_400_000L,
        )

        assertFalse(transition.insertsReviewItem)
        assertEquals(12L, transition.reviewItem.id)
        assertEquals("crase" to "revisao-crase-01", transition.reviewItem.topicId to transition.reviewItem.fixedReviewQuestionId)
        assertEquals(0, transition.reviewItem.intervalIndex)
        assertEquals(0, transition.reviewItem.consecutiveCorrect)
        assertTrue(transition.reviewItem.isActive)
        assertEquals(96_400_000L, transition.reviewItem.dueAtEpochMillis)
    }

    private fun occurrence(id: Long, at: Long) = ErrorOccurrenceEntity(
        id = id,
        origin = ErrorOccurrenceOrigin.TEXT_CORRECTION,
        lessonId = null,
        questionId = "revisao-crase-01",
        topicId = "crase",
        occurredAtEpochMillis = at,
    )
}
