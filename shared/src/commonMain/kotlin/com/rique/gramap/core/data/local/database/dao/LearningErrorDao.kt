package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.rique.gramap.core.data.local.database.ReviewItemErrorPolicy
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.ReviewItemEntity

@Dao
interface LearningErrorDao {
    @Insert
    suspend fun insertOccurrence(occurrence: ErrorOccurrenceEntity)

    @Query("SELECT * FROM review_items WHERE topicId = :topicId AND fixedReviewQuestionId = :questionId LIMIT 1")
    suspend fun findReviewItem(topicId: String, questionId: String): ReviewItemEntity?

    @Query("SELECT COUNT(*) FROM error_occurrences WHERE topicId = :topicId")
    suspend fun countOccurrencesForTopic(topicId: String): Long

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
}
