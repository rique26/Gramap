package com.rique.gramap.features.learning.domain.repository

import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.TopicReviewSession
import com.rique.gramap.features.learning.domain.model.SpacedReviewAnswerFeedback
import com.rique.gramap.features.learning.domain.model.SpacedReviewItem

interface SpacedReviewRepository {
    suspend fun getReviewTopics(): Result<List<GrammarTopic>, LearningError>

    suspend fun getTopicReviewSession(topicId: String): Result<TopicReviewSession, LearningError>

    suspend fun submitTopicReviewAnswer(
        topicId: String,
        questionId: String,
        selectedOptionIndex: Int,
    ): Result<SpacedReviewAnswerFeedback, LearningError>

    suspend fun getDueReviewItems(): Result<List<SpacedReviewItem>, LearningError>

    suspend fun getNextReviewDueAt(): Result<Long?, LearningError>

    suspend fun submitReviewAnswer(
        reviewItemId: Long,
        selectedOptionIndex: Int,
    ): Result<SpacedReviewAnswerFeedback, LearningError>

    /** Recebe apenas o tópico; texto livre e derivados nunca entram no contrato de persistência. */
    suspend fun recordTextCorrectionError(topicId: String): EmptyResult<LearningError>
}
