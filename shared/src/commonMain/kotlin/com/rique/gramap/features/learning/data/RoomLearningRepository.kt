package com.rique.gramap.features.learning.data

import com.rique.gramap.core.data.local.database.dao.LearningProgressDao
import com.rique.gramap.core.data.local.database.entity.AnswerEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceOrigin
import com.rique.gramap.core.data.local.database.entity.ProfileEntity
import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.ConfirmedLessonAnswer
import com.rique.gramap.features.learning.domain.model.LearnerProfile
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LearningHome
import com.rique.gramap.features.learning.domain.model.LearningProgressionPolicy
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonCompletionPolicy
import com.rique.gramap.features.learning.domain.model.LessonPracticePolicy
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.LessonStage
import com.rique.gramap.features.learning.domain.model.TopicErrorSummary
import com.rique.gramap.features.learning.domain.model.LearningCatalog
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import kotlinx.coroutines.CancellationException
import kotlin.random.Random
import kotlin.time.Clock

fun interface EpochMillisClock {
    fun now(): Long
}

fun interface AttemptIdFactory {
    fun create(lessonId: String, nowEpochMillis: Long): String
}

class RoomLearningRepository(
    private val dao: LearningProgressDao,
    private val catalog: LearningCatalog,
    private val clock: EpochMillisClock = EpochMillisClock { Clock.System.now().toEpochMilliseconds() },
    private val attemptIdFactory: AttemptIdFactory = AttemptIdFactory { lessonId, now ->
        "$lessonId-$now-${Random.nextLong().toULong().toString(16)}"
    },
) : LearningRepository {

    override suspend fun getHome(): Result<LearningHome, LearningError> = safely {
        val profileEntity = dao.getLocalProfile()
        val progressRows = dao.getAllProgress()
        val activeLessonId = dao.getInProgress()?.lessonId
        val progressById = progressRows.associateBy { it.lessonId }
        val completedIds = progressRows
            .filter { it.completedAtEpochMillis != null }
            .mapTo(mutableSetOf()) { it.lessonId }
        val correctAnswers = progressRows.associate { row ->
            row.lessonId to (
                row.currentAttemptId?.let { attempt -> dao.getAnswers(attempt).count { it.isCorrect } }
                    ?: 0
                )
        }
        val stages = LearningProgressionPolicy.stages(
            lessons = catalog.lessons,
            completedLessonIds = completedIds,
            activeLessonId = activeLessonId,
            correctAnswersByLesson = correctAnswers,
        ).map { stage ->
            val progress = progressById[stage.lesson.id]
            stage.copy(
                correctAnswers = if (progress?.completedAtEpochMillis != null) {
                    // The durable answer history is retained; the first attempt score is the stable
                    // profile summary shown for a completed phase.
                    (progress.firstCompletionXp / LessonCompletionPolicy.XP_PER_CORRECT_ANSWER).toInt()
                } else stage.correctAnswers,
            )
        }
        val profile = profileEntity?.toLearnerProfile()
        Result.Success(
            LearningHome(
                profile = profile,
                stages = stages,
                continueLessonId = LearningProgressionPolicy.continuationLessonId(stages, activeLessonId),
            ),
        )
    }

    override suspend fun startProfile(displayName: String?): EmptyResult<LearningError> = safely {
        val existing = dao.getLocalProfile()
        if (existing == null) {
            dao.saveProfile(
                ProfileEntity(
                    id = LOCAL_PROFILE_ID,
                    displayName = displayName.normalizeDisplayName(),
                    xpTotal = 0,
                ),
            )
        } else if (displayName.normalizeDisplayName() != null) {
            dao.saveProfile(existing.copy(displayName = displayName.normalizeDisplayName()))
        }
        Result.Success(Unit)
    }

    override suspend fun updateDisplayName(displayName: String?): EmptyResult<LearningError> = safely {
        val profile = dao.getLocalProfile() ?: return@safely Result.Failure(LearningError.PROFILE_NOT_STARTED)
        dao.saveProfile(profile.copy(displayName = displayName.normalizeDisplayName()))
        Result.Success(Unit)
    }

    override suspend fun openLesson(lessonId: String): Result<LessonSession, LearningError> = safely {
        val lesson = catalog.lessons.firstOrNull { it.id == lessonId }
            ?: return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
        if (dao.getLocalProfile() == null) return@safely Result.Failure(LearningError.PROFILE_NOT_STARTED)

        val allProgress = dao.getAllProgress()
        val completedIds = allProgress.filter { it.completedAtEpochMillis != null }.map { it.lessonId }.toSet()
        val stages = LearningProgressionPolicy.stages(catalog.lessons, completedIds, dao.getInProgress()?.lessonId)
        if (!LearningProgressionPolicy.canOpen(lessonId, stages)) {
            return@safely Result.Failure(LearningError.LESSON_LOCKED)
        }

        val now = clock.now()
        val active = dao.getInProgress()
        if (active != null && active.lessonId != lessonId) {
            return@safely Result.Failure(LearningError.ANOTHER_LESSON_IN_PROGRESS)
        }
        val attemptId = active?.currentAttemptId ?: attemptIdFactory.create(lessonId, now)
        val progress = dao.beginAttempt(lessonId, attemptId, now)
            ?: return@safely Result.Failure(LearningError.ANOTHER_LESSON_IN_PROGRESS)
        val currentAttemptId = progress.currentAttemptId
            ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val answers = dao.getAnswers(currentAttemptId).map { it.toConfirmedAnswer() }
        Result.Success(
            LessonSession(
                lesson = lesson,
                topicNames = catalog.topics.associate { it.id to it.name },
                attemptId = currentAttemptId,
                currentQuestionIndex = progress.currentQuestionIndex.coerceIn(0, lesson.questions.size),
                confirmedAnswers = answers,
            ),
        )
    }

    override suspend fun submitAnswer(
        lessonId: String,
        attemptId: String,
        questionId: String,
        selectedOptionIndex: Int,
    ): Result<LessonAnswerFeedback, LearningError> = safely {
        val lesson = catalog.lessons.firstOrNull { it.id == lessonId }
            ?: return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
        val questionIndex = lesson.questions.indexOfFirst { it.id == questionId }
        val question = lesson.questions.getOrNull(questionIndex)
            ?: return@safely Result.Failure(LearningError.INVALID_OPTION)
        if (selectedOptionIndex !in question.options.indices) {
            return@safely Result.Failure(LearningError.INVALID_OPTION)
        }

        val alreadySaved = dao.getAnswer(attemptId, questionId)
        if (alreadySaved != null) return@safely LessonPracticePolicy.feedback(question, alreadySaved.selectedOptionIndex)

        val now = clock.now()
        val answerFeedback = when (val validation = LessonPracticePolicy.feedback(question, selectedOptionIndex)) {
            is Result.Success -> validation.data
            is Result.Failure -> return@safely validation
        }
        val isCorrect = answerFeedback.isCorrect
        val reviewQuestionId = catalog.reviewQuestions.firstOrNull { it.topicId == question.topicId }?.id
        val occurrence = if (isCorrect) null else {
            ErrorOccurrenceEntity(
                origin = ErrorOccurrenceOrigin.LESSON,
                lessonId = lessonId,
                questionId = question.id,
                topicId = question.topicId,
                occurredAtEpochMillis = now,
            )
        }
        val saved = dao.recordAnswer(
            answer = AnswerEntity(
                attemptId = attemptId,
                lessonId = lessonId,
                questionId = question.id,
                selectedOptionIndex = selectedOptionIndex,
                isCorrect = isCorrect,
                answeredAtEpochMillis = now,
            ),
            questionIndex = questionIndex,
            occurrence = occurrence,
            fixedReviewQuestionId = if (isCorrect) null else reviewQuestionId,
            firstDueAtEpochMillis = now + FIRST_REVIEW_DELAY_MILLIS,
        ) ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        LessonPracticePolicy.feedback(question, saved.selectedOptionIndex)
    }

    override suspend fun completeLesson(
        lessonId: String,
        attemptId: String,
    ): Result<LessonResult, LearningError> = safely {
        val lesson = catalog.lessons.firstOrNull { it.id == lessonId }
            ?: return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
        val progress = dao.getProgress(lessonId)
            ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val answers = dao.getAnswers(attemptId)
        if (answers.size != lesson.questions.size) {
            return@safely Result.Failure(LearningError.ANSWERS_INCOMPLETE)
        }
        val expectedXp = LessonCompletionPolicy.reward(
            activeAttemptId = progress.currentAttemptId,
            requestedAttemptId = attemptId,
            firstCompletedAtEpochMillis = progress.completedAtEpochMillis,
            correctAnswers = answers.count { it.isCorrect },
        ).xpAwarded
        val snapshot = dao.completeAttempt(
            lessonId = lessonId,
            attemptId = attemptId,
            totalQuestions = lesson.questions.size,
            completedAtEpochMillis = clock.now(),
            expectedFirstCompletionXp = expectedXp,
        ) ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val answerById = answers.associateBy { it.questionId }
        val errorCounts = lesson.questions
            .filter { question -> answerById[question.id]?.isCorrect == false }
            .groupingBy { it.topicId }
            .eachCount()
        val topicNames = catalog.topics.associate { it.id to it.name }
        Result.Success(
            LessonResult(
                lessonId = lessonId,
                correctAnswers = answers.count { it.isCorrect },
                totalQuestions = lesson.questions.size,
                incorrectAnswers = answers.count { !it.isCorrect },
                xpAwarded = snapshot.xpAwarded,
                xpTotal = snapshot.profile.xpTotal,
                errorsByTopic = errorCounts.map { (topicId, count) ->
                    TopicErrorSummary(topicId, topicNames[topicId].orEmpty(), count)
                }.sortedWith(compareByDescending<TopicErrorSummary> { it.occurrenceCount }.thenBy { it.topicName }),
            ),
        )
    }

    private suspend fun <T> safely(block: suspend () -> Result<T, LearningError>): Result<T, LearningError> =
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.Failure(LearningError.STORAGE_FAILURE)
        }

    private fun String?.normalizeDisplayName(): String? = this?.trim()?.takeIf(String::isNotEmpty)

    private fun ProfileEntity.toLearnerProfile() = LearnerProfile(
        id = id,
        displayName = displayName,
        level = LearningProgressionPolicy.levelForXp(xpTotal),
        xpTotal = xpTotal,
    )

    private fun AnswerEntity.toConfirmedAnswer() = ConfirmedLessonAnswer(
        questionId = questionId,
        selectedOptionIndex = selectedOptionIndex,
        isCorrect = isCorrect,
    )

    private companion object {
        const val LOCAL_PROFILE_ID = "local-profile"
        const val FIRST_REVIEW_DELAY_MILLIS = 86_400_000L
    }
}
