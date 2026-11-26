package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.TopicReviewSession
import com.rique.gramap.features.learning.domain.model.SpacedReviewAnswerFeedback
import com.rique.gramap.features.learning.domain.model.SpacedReviewItem
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository

class FakeSpacedReviewRepository(
    var dueItems: List<SpacedReviewItem>,
    private val nextDueAt: Long? = null,
    private val topicSessions: List<TopicReviewSession> = emptyList(),
) : SpacedReviewRepository {
    val submittedTopicQuestionIds = mutableListOf<String>()
    val submittedItemIds = mutableListOf<Long>()
    val recordedTextCorrectionTopics = mutableListOf<String>()

    override suspend fun getReviewTopics(): Result<List<GrammarTopic>, LearningError> =
        Result.Success(topicSessions.map { it.topic })

    override suspend fun getTopicReviewSession(topicId: String): Result<TopicReviewSession, LearningError> {
        val session = topicSessions.firstOrNull { it.topic.id == topicId }
            ?: return Result.Failure(LearningError.UNKNOWN_TOPIC)
        return Result.Success(session)
    }

    override suspend fun submitTopicReviewAnswer(
        topicId: String,
        questionId: String,
        selectedOptionIndex: Int,
    ): Result<SpacedReviewAnswerFeedback, LearningError> {
        val question = topicSessions.firstOrNull { it.topic.id == topicId }
            ?.questions?.firstOrNull { it.id == questionId }
            ?: return Result.Failure(LearningError.REVIEW_ITEM_UNAVAILABLE)
        if (selectedOptionIndex !in question.options.indices) {
            return Result.Failure(LearningError.INVALID_OPTION)
        }
        submittedTopicQuestionIds += questionId
        return Result.Success(
            SpacedReviewAnswerFeedback(
                isCorrect = selectedOptionIndex == question.correctOptionIndex,
                correctOptionIndex = question.correctOptionIndex,
                explanation = question.explanation,
            ),
        )
    }

    override suspend fun getDueReviewItems(): Result<List<SpacedReviewItem>, LearningError> =
        Result.Success(dueItems)

    override suspend fun getNextReviewDueAt(): Result<Long?, LearningError> = Result.Success(nextDueAt)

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
