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
    val lesson: PilotLesson,
    val availability: LessonAvailability,
    val correctAnswers: Int,
)

data class LearningHome(
    val profile: LearnerProfile?,
    val stages: List<LessonStage>,
    val continueLessonId: String?,
)

data class ConfirmedLessonAnswer(
    val questionId: String,
    val selectedOptionIndex: Int,
    val isCorrect: Boolean,
)

data class LessonSession(
    val lesson: PilotLesson,
    val topicNames: Map<String, String>,
    val attemptId: String,
    val currentQuestionIndex: Int,
    val confirmedAnswers: List<ConfirmedLessonAnswer>,
)

data class LessonAnswerFeedback(
    val questionId: String,
    val selectedOptionIndex: Int,
    val isCorrect: Boolean,
    val correctOptionIndex: Int,
    val explanation: String,
)

data class TopicErrorSummary(
    val topicId: String,
    val topicName: String,
    val occurrenceCount: Int,
)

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
