package com.rique.gramap.features.learning.domain.model

import com.rique.gramap.core.domain.Result

/** Progression over the ordered, published lesson IDs. */
object LearningProgressionPolicy {
    fun stages(
        lessons: List<CurriculumLesson>,
        completedLessonIds: Set<String>,
        activeLessonId: String?,
        correctAnswersByLesson: Map<String, Int> = emptyMap(),
        answeredQuestionsByLesson: Map<String, Int> = emptyMap(),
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
                answeredQuestions = answeredQuestionsByLesson[lesson.id] ?: if (availability == LessonAvailability.COMPLETED) lesson.questions.size else 0,
            )
        }
    }

    fun worldStages(worlds: List<CurriculumWorld>, stages: List<LessonStage>): List<WorldStage> {
        val lessonsById = stages.associateBy { it.lesson.id }
        var firstIncompletePhaseTitle: String? = null
        return worlds.map { world ->
            WorldStage(world, world.phases.map { phase ->
                val lessons = phase.lessonIds.map(lessonsById::getValue)
                val availability = when {
                    lessons.all { it.availability == LessonAvailability.COMPLETED } -> LessonAvailability.COMPLETED
                    lessons.any { it.availability == LessonAvailability.CURRENT } -> LessonAvailability.CURRENT
                    else -> LessonAvailability.LOCKED
                }
                val blockingTitle = firstIncompletePhaseTitle.takeIf { availability == LessonAvailability.LOCKED }
                if (availability != LessonAvailability.COMPLETED && firstIncompletePhaseTitle == null) {
                    firstIncompletePhaseTitle = phase.title
                }
                PhaseStage(phase, lessons, availability, blockingTitle)
            })
        }
    }

    fun continuationLessonId(stages: List<LessonStage>, activeLessonId: String?): String? =
        activeLessonId ?: stages.firstOrNull { it.availability == LessonAvailability.CURRENT }?.lesson?.id

    fun canOpen(lessonId: String, stages: List<LessonStage>, worlds: List<WorldStage> = emptyList()): Boolean {
        val lesson = stages.firstOrNull { it.lesson.id == lessonId } ?: return false
        if (lesson.availability == LessonAvailability.LOCKED) return false
        val phase = worlds.asSequence().flatMap { it.phases.asSequence() }
            .firstOrNull { lessonId in it.phase.lessonIds }
        return phase?.availability != LessonAvailability.LOCKED
    }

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
    fun feedback(question: CatalogQuestion, selectedOptionIndex: Int): Result<LessonAnswerFeedback, LearningError> =
        feedback(question, LessonAnswer.Choice(selectedOptionIndex))

    fun feedback(question: LessonExercise, answer: LessonAnswer): Result<LessonAnswerFeedback, LearningError> {
        val isCorrect: Boolean
        val correct: String
        when (question) {
            is CatalogQuestion -> {
                val choice = answer as? LessonAnswer.Choice ?: return Result.Failure(LearningError.INVALID_OPTION)
                if (choice.optionIndex !in question.options.indices) return Result.Failure(LearningError.INVALID_OPTION)
                isCorrect = choice.optionIndex == question.correctOptionIndex
                correct = question.options[question.correctOptionIndex]
            }
            is PhraseBuildingExercise -> {
                val phrase = answer as? LessonAnswer.Phrase ?: return Result.Failure(LearningError.INVALID_OPTION)
                if (phrase.pieceIds.size != question.pieces.size || phrase.pieceIds.toSet() != question.pieces.map { it.id }.toSet()) {
                    return Result.Failure(LearningError.INVALID_OPTION)
                }
                isCorrect = phrase.pieceIds == question.correctPieceIds
                correct = question.correctPieceIds.mapNotNull { id -> question.pieces.firstOrNull { it.id == id }?.text }.joinToString(" ")
            }
            is ErrorHuntExercise -> {
                val span = answer as? LessonAnswer.ErrorSpan ?: return Result.Failure(LearningError.INVALID_OPTION)
                if (question.spans.none { it.id == span.spanId }) return Result.Failure(LearningError.INVALID_OPTION)
                isCorrect = span.spanId == question.targetSpanId
                correct = question.correction
            }
        }
        return Result.Success(LessonAnswerFeedback(question.id, answer, isCorrect, correct, question.explanation))
    }
}
