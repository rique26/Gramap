package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.ColumnInfo
import com.rique.gramap.core.data.local.database.ReviewItemErrorPolicy
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceOrigin
import com.rique.gramap.core.data.local.database.entity.ReviewItemEntity
import com.rique.gramap.features.learning.domain.model.SpacedReviewPolicy
import com.rique.gramap.features.learning.domain.model.SpacedReviewProgress

data class TopicErrorOccurrenceCount(
    val topicId: String,
    @ColumnInfo(name = "occurrenceCount") val occurrenceCount: Long,
)

@Dao
interface LearningErrorDao {
    @Insert
    suspend fun insertOccurrence(occurrence: ErrorOccurrenceEntity)

    @Query("SELECT * FROM review_items WHERE topicId = :topicId AND fixedReviewQuestionId = :questionId LIMIT 1")
    suspend fun findReviewItem(topicId: String, questionId: String): ReviewItemEntity?

    @Query("SELECT * FROM review_items WHERE isActive = 1 AND dueAtEpochMillis <= :throughEpochMillis ORDER BY dueAtEpochMillis ASC, id ASC")
    suspend fun getDueReviewItems(throughEpochMillis: Long): List<ReviewItemEntity>

    @Query("SELECT MIN(dueAtEpochMillis) FROM review_items WHERE isActive = 1 AND dueAtEpochMillis > :throughEpochMillis")
    suspend fun getNextReviewDueAt(throughEpochMillis: Long): Long?

    @Query("SELECT * FROM review_items WHERE id = :id LIMIT 1")
    suspend fun findReviewItemById(id: Long): ReviewItemEntity?

    @Query("SELECT COUNT(*) FROM error_occurrences WHERE topicId = :topicId")
    suspend fun countOccurrencesForTopic(topicId: String): Long

    @Query("SELECT topicId, COUNT(*) AS occurrenceCount FROM error_occurrences GROUP BY topicId")
    suspend fun getOccurrenceCountsByTopic(): List<TopicErrorOccurrenceCount>

    @Query("SELECT COUNT(*) FROM review_items WHERE topicId = :topicId")
    suspend fun countReviewItemsForTopic(topicId: String): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReviewItem(item: ReviewItemEntity)

    @Update
    suspend fun updateReviewItem(item: ReviewItemEntity)

    /**
     * Cada erro acrescenta uma ocorrência estatística e reabre o item deduplicado na mesma transação.
     * Atualizar a fila nunca remove nem substitui linhas de `error_occurrences`.
     */
    @Transaction
    suspend fun recordIncorrectAnswer(
        occurrence: ErrorOccurrenceEntity,
        fixedReviewQuestionId: String,
        firstDueAtEpochMillis: Long,
    ) {
        val existing = findReviewItem(occurrence.topicId, fixedReviewQuestionId)
        val transition = ReviewItemErrorPolicy.apply(
            existing = existing,
            occurrence = occurrence,
            fixedReviewQuestionId = fixedReviewQuestionId,
            firstDueAtEpochMillis = firstDueAtEpochMillis,
        )
        insertOccurrence(transition.occurrence)

        if (transition.insertsReviewItem) {
            insertReviewItem(transition.reviewItem)
        } else {
            updateReviewItem(transition.reviewItem)
        }
    }

    /** Persiste a resposta e a alteração do vencimento atomicamente, ignorando item vencido já consumido. */
    @Transaction
    suspend fun recordReviewAnswer(
        reviewItemId: Long,
        isCorrect: Boolean,
        answeredAtEpochMillis: Long,
        throughEpochMillis: Long,
        firstDueAtEpochMillis: Long,
    ): ReviewItemEntity? {
        val existing = findReviewItemById(reviewItemId) ?: return null
        if (!existing.isActive || existing.dueAtEpochMillis > throughEpochMillis) return null

        if (isCorrect) {
            val schedule = SpacedReviewPolicy.answer(
                progress = SpacedReviewProgress(
                    intervalIndex = existing.intervalIndex,
                    consecutiveCorrect = existing.consecutiveCorrect,
                    isActive = existing.isActive,
                ),
                isCorrect = true,
                answeredAtEpochMillis = answeredAtEpochMillis,
                timeZone = kotlinx.datetime.TimeZone.currentSystemDefault(),
            )
            val updated = existing.copy(
                intervalIndex = schedule.intervalIndex,
                consecutiveCorrect = schedule.consecutiveCorrect,
                isActive = schedule.isActive,
                dueAtEpochMillis = schedule.dueAtEpochMillis,
                updatedAtEpochMillis = answeredAtEpochMillis,
            )
            updateReviewItem(updated)
            return updated
        }

        val occurrence = ErrorOccurrenceEntity(
            origin = ErrorOccurrenceOrigin.REVIEW,
            lessonId = null,
            questionId = existing.fixedReviewQuestionId,
            topicId = existing.topicId,
            occurredAtEpochMillis = answeredAtEpochMillis,
        )
        val transition = ReviewItemErrorPolicy.apply(
            existing = existing,
            occurrence = occurrence,
            fixedReviewQuestionId = existing.fixedReviewQuestionId,
            firstDueAtEpochMillis = firstDueAtEpochMillis,
        )
        insertOccurrence(transition.occurrence)
        updateReviewItem(transition.reviewItem)
        return transition.reviewItem
    }
}
