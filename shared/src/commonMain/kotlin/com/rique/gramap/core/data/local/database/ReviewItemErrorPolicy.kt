package com.rique.gramap.core.data.local.database

import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceOrigin
import com.rique.gramap.core.data.local.database.entity.ReviewItemEntity

data class IncorrectAnswerTransition(
    val occurrence: ErrorOccurrenceEntity,
    val reviewItem: ReviewItemEntity,
    val insertsReviewItem: Boolean,
)

/** Registra uma ocorrência nova e calcula a reabertura do único item de revisão correspondente. */
object ReviewItemErrorPolicy {
    fun apply(
        existing: ReviewItemEntity?,
        occurrence: ErrorOccurrenceEntity,
        fixedReviewQuestionId: String,
        firstDueAtEpochMillis: Long,
    ): IncorrectAnswerTransition {
        require(fixedReviewQuestionId.isNotBlank())
        require(occurrence.topicId.isNotBlank())
        require(occurrence.questionId.isNotBlank())
        require(
            occurrence.origin == ErrorOccurrenceOrigin.LESSON ||
                occurrence.origin == ErrorOccurrenceOrigin.TEXT_CORRECTION ||
                occurrence.origin == ErrorOccurrenceOrigin.REVIEW,
        )
        if (occurrence.origin != ErrorOccurrenceOrigin.LESSON) {
            require(occurrence.lessonId == null)
            require(occurrence.questionId == fixedReviewQuestionId)
        }
        require(
            existing == null ||
                (existing.topicId == occurrence.topicId && existing.fixedReviewQuestionId == fixedReviewQuestionId),
        )

        val reviewItem = ReviewItemEntity(
            id = existing?.id ?: 0,
            topicId = occurrence.topicId,
            fixedReviewQuestionId = fixedReviewQuestionId,
            dueAtEpochMillis = firstDueAtEpochMillis,
            intervalIndex = 0,
            consecutiveCorrect = 0,
            isActive = true,
            createdAtEpochMillis = existing?.createdAtEpochMillis ?: occurrence.occurredAtEpochMillis,
            updatedAtEpochMillis = occurrence.occurredAtEpochMillis,
        )
        return IncorrectAnswerTransition(
            occurrence = occurrence,
            reviewItem = reviewItem,
            insertsReviewItem = existing == null,
        )
    }
}
