package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.rique.gramap.core.data.local.database.entity.AnswerEntity
import com.rique.gramap.core.data.local.database.entity.AttemptContentEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.LessonProgressEntity
import com.rique.gramap.core.data.local.database.entity.ProfileEntity
import com.rique.gramap.core.data.local.database.entity.ReviewItemEntity

data class LessonCompletionSnapshot(
    val progress: LessonProgressEntity,
    val profile: ProfileEntity,
    val answers: List<AnswerEntity>,
    val xpAwarded: Long,
)

@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM user_profiles LIMIT 1")
    suspend fun getLocalProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getProgress(lessonId: String): LessonProgressEntity?

    @Query("SELECT * FROM lesson_progress ORDER BY lessonId")
    suspend fun getAllProgress(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE currentAttemptId IS NOT NULL LIMIT 1")
    suspend fun getInProgress(): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM answers WHERE attemptId = :attemptId ORDER BY id")
    suspend fun getAnswers(attemptId: String): List<AnswerEntity>

    @Query("SELECT * FROM answers WHERE attemptId = :attemptId AND questionId = :questionId LIMIT 1")
    suspend fun getAnswer(attemptId: String, questionId: String): AnswerEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAnswer(answer: AnswerEntity): Long

    @Insert
    suspend fun insertErrorOccurrence(occurrence: ErrorOccurrenceEntity)

    @Query("SELECT * FROM review_items WHERE topicId = :topicId AND fixedReviewQuestionId = :questionId LIMIT 1")
    suspend fun getReviewItem(topicId: String, questionId: String): ReviewItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReviewItem(item: ReviewItemEntity)

    @Update
    suspend fun updateReviewItem(item: ReviewItemEntity)

    @Query("SELECT * FROM attempt_content WHERE attemptId = :attemptId AND lessonId = :lessonId")
    suspend fun getAttemptContent(attemptId: String, lessonId: String): AttemptContentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttemptContent(content: AttemptContentEntity)

    @Transaction
    suspend fun beginAttempt(
        lessonId: String,
        attemptId: String,
        startedAtEpochMillis: Long,
        lessonVersion: Int = 1,
    ): LessonProgressEntity? {
        val activeProgress = getInProgress()
        if (activeProgress != null) {
            return activeProgress.takeIf { it.lessonId == lessonId }
        }

        val existing = getProgress(lessonId)
        val started = existing?.copy(
            currentAttemptId = attemptId,
            currentQuestionIndex = 0,
            startedAtEpochMillis = startedAtEpochMillis,
        ) ?: LessonProgressEntity(
            lessonId = lessonId,
            currentAttemptId = attemptId,
            currentQuestionIndex = 0,
            startedAtEpochMillis = startedAtEpochMillis,
            completedAtEpochMillis = null,
            firstCompletionXp = 0,
        )
        insertAttemptContent(AttemptContentEntity(attemptId, lessonId, lessonVersion))
        saveProgress(started)
        return started
    }

    /**
     * Persists a single answer and its derived error occurrence in one transaction. The progress
     * index is advanced only after the currently pending question has been stored successfully.
     */
    @Transaction
    suspend fun recordAnswer(
        answer: AnswerEntity,
        questionIndex: Int,
        occurrence: ErrorOccurrenceEntity?,
        fixedReviewQuestionId: String?,
        firstDueAtEpochMillis: Long,
    ): AnswerEntity? {
        getAnswer(answer.attemptId, answer.questionId)?.let { return it }
        val progress = getProgress(answer.lessonId) ?: return null
        if (progress.currentAttemptId != answer.attemptId || progress.currentQuestionIndex != questionIndex) {
            return null
        }

        val insertedId = insertAnswer(answer)
        if (insertedId < 0) return getAnswer(answer.attemptId, answer.questionId)
        saveProgress(progress.copy(currentQuestionIndex = questionIndex + 1))

        if (!answer.isCorrect && occurrence != null && fixedReviewQuestionId != null) {
            val existing = getReviewItem(occurrence.topicId, fixedReviewQuestionId)
            val transition = com.rique.gramap.core.data.local.database.ReviewItemErrorPolicy.apply(
                existing = existing,
                occurrence = occurrence,
                fixedReviewQuestionId = fixedReviewQuestionId,
                firstDueAtEpochMillis = firstDueAtEpochMillis,
            )
            insertErrorOccurrence(transition.occurrence)
            if (transition.insertsReviewItem) insertReviewItem(transition.reviewItem)
            else updateReviewItem(transition.reviewItem)
        }

        return answer.copy(id = insertedId)
    }

    @Transaction
    suspend fun completeAttempt(
        lessonId: String,
        attemptId: String,
        totalQuestions: Int,
        completedAtEpochMillis: Long,
        expectedFirstCompletionXp: Long,
    ): LessonCompletionSnapshot? {
        val progress = getProgress(lessonId) ?: return null
        val answers = getAnswers(attemptId)
        if (answers.size != totalQuestions) return null
        val profile = getLocalProfile() ?: return null

        val isActiveAttempt = progress.currentAttemptId == attemptId
        val isAlreadyCompletedAttempt = progress.currentAttemptId == null && progress.completedAtEpochMillis != null
        if (!isActiveAttempt && !isAlreadyCompletedAttempt) return null

        val xpAwarded = if (isActiveAttempt && progress.completedAtEpochMillis == null) {
            expectedFirstCompletionXp
        } else {
            0L
        }
        val updatedProfile = profile.copy(xpTotal = profile.xpTotal + xpAwarded)
        val updatedProgress = progress.copy(
            currentAttemptId = null,
            currentQuestionIndex = totalQuestions,
            startedAtEpochMillis = null,
            completedAtEpochMillis = progress.completedAtEpochMillis ?: completedAtEpochMillis,
            firstCompletionXp = if (progress.completedAtEpochMillis == null) xpAwarded else progress.firstCompletionXp,
        )
        if (isActiveAttempt) {
            saveProfile(updatedProfile)
            saveProgress(updatedProgress)
        }

        return LessonCompletionSnapshot(
            progress = if (isActiveAttempt) updatedProgress else progress,
            profile = updatedProfile,
            answers = answers,
            xpAwarded = xpAwarded,
        )
    }
}
