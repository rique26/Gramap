package com.rique.gramap.features.learning.domain.model

data class LearnerProfile(
    val id: String,
    val displayName: String?,
    val level: Int,
    val xpTotal: Long,
)

enum class LessonAvailability {
    COMPLETED,
    CURRENT,
    LOCKED,
}

data class LessonStage(
    val lesson: CurriculumLesson,
    val availability: LessonAvailability,
    val correctAnswers: Int,
    val answeredQuestions: Int = 0,
)

data class LearningHome(
    val profile: LearnerProfile?,
    val stages: List<LessonStage>,
    val continueLessonId: String?,
    val worlds: List<WorldStage> = emptyList(),
)

data class PhaseStage(
    val phase: CurriculumPhase,
    val lessons: List<LessonStage>,
    val availability: LessonAvailability,
    val blockingPhaseTitle: String?,
)

data class WorldStage(
    val world: CurriculumWorld,
    val phases: List<PhaseStage>,
)

data class ConfirmedLessonAnswer(
    val questionId: String,
    val answer: LessonAnswer,
    val isCorrect: Boolean,
)

data class LessonSession(
    val lesson: CurriculumLesson,
    val topicNames: Map<String, String>,
    val attemptId: String,
    val currentQuestionIndex: Int,
    val confirmedAnswers: List<ConfirmedLessonAnswer>,
)

data class LessonAnswerFeedback(
    val questionId: String,
    val answer: LessonAnswer,
    val isCorrect: Boolean,
    val correctAnswer: String,
    val explanation: String,
)

data class TopicErrorSummary(
    val topicId: String,
    val topicName: String,
    val occurrenceCount: Int,
)

data class LearningStatistics(
    val completedLessons: Int,
    val totalLessons: Int,
    val xpTotal: Long,
    val topicsWithErrors: List<TopicErrorSummary>,
    val pilotHistory: List<String> = emptyList(),
) {
    val completionPercent: Int
        get() = if (totalLessons <= 0) 0 else ((completedLessons.toLong() * 100L) / totalLessons)
            .coerceIn(0L, 100L)
            .toInt()
}

object LearningStatisticsPolicy {
    fun build(
        catalog: LearningCatalog,
        completedLessonIds: Set<String>,
        xpTotal: Long,
        errorOccurrencesByTopic: Map<String, Long>,
    ): LearningStatistics {
        val publishedLessonIds = catalog.lessons.mapTo(mutableSetOf()) { it.id }
        val topicNames = catalog.topics.associate { it.id to it.name }
        val topicsWithErrors = errorOccurrencesByTopic.mapNotNull { (topicId, occurrenceCount) ->
            val topicName = topicNames[topicId] ?: return@mapNotNull null
            if (occurrenceCount <= 0L) return@mapNotNull null
            TopicErrorSummary(
                topicId = topicId,
                topicName = topicName,
                occurrenceCount = occurrenceCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            )
        }.sortedWith(
            compareByDescending<TopicErrorSummary> { it.occurrenceCount }
                .thenBy { it.topicName },
        )

        return LearningStatistics(
            completedLessons = publishedLessonIds.count { it in completedLessonIds },
            totalLessons = publishedLessonIds.size,
            xpTotal = xpTotal.coerceAtLeast(0L),
            topicsWithErrors = topicsWithErrors,
            pilotHistory = catalog.historicalLessons
                .filter { it.version == 1 && it.id in completedLessonIds && it.id !in publishedLessonIds }
                .map { it.title },
        )
    }
}

data class LessonResult(
    val lessonId: String,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val incorrectAnswers: Int,
    val xpAwarded: Long,
    val xpTotal: Long,
    val errorsByTopic: List<TopicErrorSummary>,
)

enum class LearningError : com.rique.gramap.core.domain.Error {
    PROFILE_NOT_STARTED,
    UNKNOWN_LESSON,
    LESSON_LOCKED,
    ANOTHER_LESSON_IN_PROGRESS,
    INVALID_OPTION,
    LESSON_NOT_IN_PROGRESS,
    ANSWERS_INCOMPLETE,
    UNKNOWN_TOPIC,
    REVIEW_ITEM_UNAVAILABLE,
    STORAGE_FAILURE,
}
