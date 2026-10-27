package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.SpacedReviewAnswerFeedback
import com.rique.gramap.features.learning.domain.model.SpacedReviewItem
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository

class FakeSpacedReviewRepository(
    var dueItems: List<SpacedReviewItem>,
) : SpacedReviewRepository {
    val submittedItemIds = mutableListOf<Long>()
    val recordedTextCorrectionTopics = mutableListOf<String>()

    override suspend fun getDueReviewItems(): Result<List<SpacedReviewItem>, LearningError> =
        Result.Success(dueItems)

    override suspend fun submitReviewAnswer(
        reviewItemId: Long,
        selectedOptionIndex: Int,
    ): Result<SpacedReviewAnswerFeedback, LearningError> {
        val item = dueItems.firstOrNull { it.id == reviewItemId }
            ?: return Result.Failure(LearningError.REVIEW_ITEM_UNAVAILABLE)
        if (selectedOptionIndex !in item.question.options.indices) {
            return Result.Failure(LearningError.INVALID_OPTION)
        }
        submittedItemIds += reviewItemId
        dueItems = dueItems.filterNot { it.id == reviewItemId }
        return Result.Success(
            SpacedReviewAnswerFeedback(
                isCorrect = selectedOptionIndex == item.question.correctOptionIndex,
                correctOptionIndex = item.question.correctOptionIndex,
                explanation = item.question.explanation,
            ),
        )
    }

    override suspend fun recordTextCorrectionError(topicId: String): EmptyResult<LearningError> {
        recordedTextCorrectionTopics += topicId
        return Result.Success(Unit)
    }
}
