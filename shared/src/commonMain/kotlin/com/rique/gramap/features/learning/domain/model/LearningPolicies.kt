package com.rique.gramap.features.learning.domain.model

import com.rique.gramap.core.domain.Result

/** Pure progression rules for the ordered content included in the pilot. */
object LearningProgressionPolicy {
    fun stages(
        lessons: List<PilotLesson>,
        completedLessonIds: Set<String>,
        activeLessonId: String?,
        correctAnswersByLesson: Map<String, Int> = emptyMap(),
    ): List<LessonStage> {
        val firstIncompleteIndex = lessons.indexOfFirst { it.id !in completedLessonIds }
        return lessons.mapIndexed { index, lesson ->
            val availability = when {
                lesson.id in completedLessonIds -> LessonAvailability.COMPLETED
                index == firstIncompleteIndex -> LessonAvailability.CURRENT
                else -> LessonAvailability.LOCKED
            }
            LessonStage(
                lesson = lesson,
                availability = availability,
                correctAnswers = correctAnswersByLesson[lesson.id] ?: 0,
            )
        }
    }

    fun continuationLessonId(stages: List<LessonStage>, activeLessonId: String?): String? =
        activeLessonId ?: stages.firstOrNull { it.availability == LessonAvailability.CURRENT }?.lesson?.id

    fun canOpen(lessonId: String, stages: List<LessonStage>): Boolean =
        stages.firstOrNull { it.lesson.id == lessonId }
            ?.availability
            ?.let { it != LessonAvailability.LOCKED }
            ?: false

    fun levelForXp(xpTotal: Long): Int =
        (xpTotal.coerceAtLeast(0) / XP_PER_LEVEL + 1)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()

    const val XP_PER_LEVEL = 100L
}

data class CompletionReward(
    val xpAwarded: Long,
    val recordsFirstCompletion: Boolean,
)

object LessonCompletionPolicy {
    fun reward(
        activeAttemptId: String?,
        requestedAttemptId: String,
        firstCompletedAtEpochMillis: Long?,
        correctAnswers: Int,
    ): CompletionReward {
        require(correctAnswers >= 0)
        if (activeAttemptId != requestedAttemptId || firstCompletedAtEpochMillis != null) {
            return CompletionReward(xpAwarded = 0, recordsFirstCompletion = false)
        }
        return CompletionReward(
            xpAwarded = correctAnswers.toLong() * XP_PER_CORRECT_ANSWER,
            recordsFirstCompletion = true,
        )
    }

    const val XP_PER_CORRECT_ANSWER = 10L
}

object LessonPracticePolicy {
    fun feedback(question: CatalogQuestion, selectedOptionIndex: Int): Result<LessonAnswerFeedback, LearningError> {
        if (selectedOptionIndex !in question.options.indices) {
            return Result.Failure(LearningError.INVALID_OPTION)
        }
        return Result.Success(
            LessonAnswerFeedback(
                questionId = question.id,
                selectedOptionIndex = selectedOptionIndex,
                isCorrect = selectedOptionIndex == question.correctOptionIndex,
                correctOptionIndex = question.correctOptionIndex,
                explanation = question.explanation,
            ),
        )
    }
}
