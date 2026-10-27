package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.ConfirmedLessonAnswer
import com.rique.gramap.features.learning.domain.model.LearnerProfile
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LearningHome
import com.rique.gramap.features.learning.domain.model.LearningStatistics
import com.rique.gramap.features.learning.domain.model.LearningStatisticsPolicy
import com.rique.gramap.features.learning.domain.model.LearningProgressionPolicy
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.model.LessonCompletionPolicy
import com.rique.gramap.features.learning.domain.model.LessonPracticePolicy
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.TopicErrorSummary
import com.rique.gramap.features.learning.domain.repository.LearningRepository

/** In-memory fake: keeps profile, attempt answers and first-completion XP across ViewModels. */
class FakeLearningRepository : LearningRepository {
    private data class Attempt(
        val lessonId: String,
        val id: String,
        val answers: MutableList<ConfirmedLessonAnswer> = mutableListOf(),
        var completed: Boolean = false,
    )

    private var profile: LearnerProfile? = null
    private val attempts = mutableMapOf<String, Attempt>()
    private val completedLessonIds = mutableSetOf<String>()
    private val firstCompletionCorrectAnswers = mutableMapOf<String, Int>()
    private val errorOccurrencesByTopic = mutableMapOf<String, Long>()
    private var activeAttemptId: String? = null
    private var attemptNumber = 0

    var statisticsError: LearningError? = null

    override suspend fun getHome(): Result<LearningHome, LearningError> {
        val active = activeAttemptId?.let(attempts::get)
        val stages = LearningProgressionPolicy.stages(
            lessons = PilotCatalog.content.lessons,
            completedLessonIds = completedLessonIds,
            activeLessonId = active?.lessonId,
            correctAnswersByLesson = firstCompletionCorrectAnswers,
        )
        return Result.Success(
            LearningHome(
                profile = profile,
                stages = stages,
                continueLessonId = LearningProgressionPolicy.continuationLessonId(stages, active?.lessonId),
            ),
        )
    }

    override suspend fun getStatistics(): Result<LearningStatistics, LearningError> {
        statisticsError?.let { return Result.Failure(it) }
        return Result.Success(
            LearningStatisticsPolicy.build(
                catalog = PilotCatalog.content,
                completedLessonIds = completedLessonIds,
                xpTotal = profile?.xpTotal ?: 0L,
                errorOccurrencesByTopic = errorOccurrencesByTopic,
            ),
        )
    }

    override suspend fun startProfile(displayName: String?): EmptyResult<LearningError> {
        if (profile == null) {
            profile = LearnerProfile("local-profile", displayName.normalizeName(), 1, 0)
        }
        return Result.Success(Unit)
    }

    override suspend fun updateDisplayName(displayName: String?): EmptyResult<LearningError> {
        val current = profile ?: return Result.Failure(LearningError.PROFILE_NOT_STARTED)
        val normalized = displayName.normalizeName()
        profile = current.copy(displayName = normalized)
        return Result.Success(Unit)
    }

    override suspend fun openLesson(lessonId: String): Result<LessonSession, LearningError> {
        val lesson = PilotCatalog.content.lessons.firstOrNull { it.id == lessonId }
            ?: return Result.Failure(LearningError.UNKNOWN_LESSON)
        if (profile == null) return Result.Failure(LearningError.PROFILE_NOT_STARTED)
        val stages = LearningProgressionPolicy.stages(
            PilotCatalog.content.lessons,
            completedLessonIds,
            activeAttemptId?.let(attempts::get)?.lessonId,
        )
        if (!LearningProgressionPolicy.canOpen(lessonId, stages)) {
            return Result.Failure(LearningError.LESSON_LOCKED)
        }
        val active = activeAttemptId?.let(attempts::get)
        if (active != null && active.lessonId != lessonId) {
            return Result.Failure(LearningError.ANOTHER_LESSON_IN_PROGRESS)
        }
        val attempt = active ?: Attempt(lessonId, "$lessonId-${++attemptNumber}").also {
            attempts[it.id] = it
            activeAttemptId = it.id
        }
        return Result.Success(
            LessonSession(
                lesson = lesson,
                topicNames = PilotCatalog.content.topics.associate { it.id to it.name },
                attemptId = attempt.id,
                currentQuestionIndex = attempt.answers.size,
                confirmedAnswers = attempt.answers.toList(),
            ),
        )
    }

    override suspend fun submitAnswer(
        lessonId: String,
        attemptId: String,
        questionId: String,
        answer: LessonAnswer,
    ): Result<LessonAnswerFeedback, LearningError> {
        val attempt = attempts[attemptId]?.takeIf { it.lessonId == lessonId }
            ?: return Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val question = PilotCatalog.content.lessons.first { it.id == lessonId }.questions
            .firstOrNull { it.id == questionId }
            ?: return Result.Failure(LearningError.INVALID_OPTION)
        val existing = attempt.answers.firstOrNull { it.questionId == questionId }
        if (existing != null) return LessonPracticePolicy.feedback(question, existing.answer)
        if (activeAttemptId != attemptId || attempt.answers.size != questionIndex(lessonId, questionId)) {
            return Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        }
        val feedback = when (val result = LessonPracticePolicy.feedback(question, answer)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        attempt.answers += ConfirmedLessonAnswer(questionId, answer, feedback.isCorrect)
        if (!feedback.isCorrect) {
            errorOccurrencesByTopic[question.topicId] = (errorOccurrencesByTopic[question.topicId] ?: 0L) + 1L
        }
        return Result.Success(feedback)
    }

    override suspend fun completeLesson(lessonId: String, attemptId: String): Result<LessonResult, LearningError> {
        val attempt = attempts[attemptId]?.takeIf { it.lessonId == lessonId }
            ?: return Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val lesson = PilotCatalog.content.lessons.first { it.id == lessonId }
        if (attempt.answers.size != lesson.questions.size) return Result.Failure(LearningError.ANSWERS_INCOMPLETE)
        val firstCompletionAt = if (lessonId in completedLessonIds) 1L else null
        val reward = LessonCompletionPolicy.reward(
            activeAttemptId = activeAttemptId,
            requestedAttemptId = attemptId,
            firstCompletedAtEpochMillis = firstCompletionAt,
            correctAnswers = attempt.answers.count { it.isCorrect },
        )
        if (activeAttemptId == attemptId) {
            if (lessonId !in completedLessonIds) {
                completedLessonIds += lessonId
                firstCompletionCorrectAnswers[lessonId] = attempt.answers.count { it.isCorrect }
                profile = profile?.let { current ->
                    val xpTotal = current.xpTotal + reward.xpAwarded
                    current.copy(xpTotal = xpTotal, level = LearningProgressionPolicy.levelForXp(xpTotal))
                }
            }
            activeAttemptId = null
            attempt.completed = true
        }
        val byQuestion = attempt.answers.associateBy { it.questionId }
        val errorsByTopic = lesson.questions
            .filter { byQuestion[it.id]?.isCorrect == false }
            .groupingBy { it.topicId }
            .eachCount()
            .map { (topicId, count) ->
                TopicErrorSummary(
                    topicId = topicId,
                    topicName = PilotCatalog.content.topics.first { it.id == topicId }.name,
                    occurrenceCount = count,
                )
            }
            .sortedWith(compareByDescending<TopicErrorSummary> { it.occurrenceCount }.thenBy { it.topicName })
        return Result.Success(
            LessonResult(
                lessonId = lessonId,
                correctAnswers = attempt.answers.count { it.isCorrect },
                totalQuestions = lesson.questions.size,
                incorrectAnswers = attempt.answers.count { !it.isCorrect },
                xpAwarded = reward.xpAwarded,
                xpTotal = profile?.xpTotal ?: 0,
                errorsByTopic = errorsByTopic,
            ),
        )
    }

    private fun questionIndex(lessonId: String, questionId: String): Int =
        PilotCatalog.content.lessons.first { it.id == lessonId }.questions.indexOfFirst { it.id == questionId }

    private fun String?.normalizeName(): String? = this?.trim()?.takeIf(String::isNotEmpty)
}
