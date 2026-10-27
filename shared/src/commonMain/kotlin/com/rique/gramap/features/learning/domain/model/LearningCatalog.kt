package com.rique.gramap.features.learning.domain.model

data class GrammarTopic(
    val id: String,
    val name: String,
)

sealed interface LessonExercise {
    val id: String
    val prompt: String
    val topicId: String
    val explanation: String
}

data class CatalogQuestion(
    override val id: String,
    override val prompt: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    override val topicId: String,
    override val explanation: String,
) : LessonExercise

data class PhrasePiece(val id: String, val text: String)

data class PhraseBuildingExercise(
    override val id: String,
    override val prompt: String,
    val pieces: List<PhrasePiece>,
    val correctPieceIds: List<String>,
    override val topicId: String,
    override val explanation: String,
) : LessonExercise

data class ErrorHuntSpan(val id: String, val text: String)

data class ErrorHuntExercise(
    override val id: String,
    override val prompt: String,
    val spans: List<ErrorHuntSpan>,
    val targetSpanId: String,
    val correction: String,
    override val topicId: String,
    override val explanation: String,
) : LessonExercise

sealed interface LessonAnswer {
    data class Choice(val optionIndex: Int) : LessonAnswer
    data class Phrase(val pieceIds: List<String>) : LessonAnswer
    data class ErrorSpan(val spanId: String) : LessonAnswer
}

data class PilotLesson(
    val id: String,
    val title: String,
    val theme: String,
    val questions: List<LessonExercise>,
)

data class LearningCatalog(
    val topics: List<GrammarTopic>,
    val lessons: List<PilotLesson>,
    val reviewQuestions: List<CatalogQuestion>,
)

enum class CatalogIssueCode {
    EMPTY_CATALOG,
    BLANK_TOPIC_ID,
    DUPLICATE_TOPIC_ID,
    BLANK_TOPIC_NAME,
    BLANK_LESSON_ID,
    DUPLICATE_LESSON_ID,
    BLANK_LESSON_TITLE,
    BLANK_LESSON_THEME,
    INVALID_LESSON_QUESTION_COUNT,
    BLANK_QUESTION_ID,
    DUPLICATE_QUESTION_ID,
    BLANK_QUESTION_PROMPT,
    INVALID_OPTION_COUNT,
    BLANK_OPTION,
    DUPLICATE_OPTION,
    INVALID_CORRECT_OPTION_INDEX,
    INVALID_EXERCISE,
    INVALID_PHRASE_ORDER,
    INVALID_ERROR_TARGET,
    INVALID_ERROR_SPANS,
    MISSING_EXERCISE_FORMAT,
    UNKNOWN_TOPIC,
    BLANK_EXPLANATION,
    MISSING_REVIEW_QUESTION,
    DUPLICATE_REVIEW_QUESTION,
}

data class CatalogValidationIssue(
    val code: CatalogIssueCode,
    val path: String,
)

fun LearningCatalog.validate(): List<CatalogValidationIssue> {
    val issues = mutableListOf<CatalogValidationIssue>()
    if (lessons.isEmpty()) issues += CatalogValidationIssue(CatalogIssueCode.EMPTY_CATALOG, "lessons")

    val topicIds = mutableSetOf<String>()
    topics.forEachIndexed { index, topic ->
        val path = "topics[$index]"
        if (topic.id.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_TOPIC_ID, path)
        if (!topicIds.add(topic.id)) issues += CatalogValidationIssue(CatalogIssueCode.DUPLICATE_TOPIC_ID, path)
        if (topic.name.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_TOPIC_NAME, path)
    }

    val lessonIds = mutableSetOf<String>()
    val questionIds = mutableSetOf<String>()
    val lessonTopicIds = mutableSetOf<String>()
    lessons.forEachIndexed { lessonIndex, lesson ->
        val path = "lessons[$lessonIndex]"
        val lessonFormats = mutableSetOf<String>()
        if (lesson.id.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_LESSON_ID, path)
        if (!lessonIds.add(lesson.id)) issues += CatalogValidationIssue(CatalogIssueCode.DUPLICATE_LESSON_ID, path)
        if (lesson.title.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_LESSON_TITLE, path)
        if (lesson.theme.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_LESSON_THEME, path)
        if (lesson.questions.size !in 3..6) {
            issues += CatalogValidationIssue(CatalogIssueCode.INVALID_LESSON_QUESTION_COUNT, path)
        }
        lesson.questions.forEachIndexed { questionIndex, question ->
            val questionPath = "$path.questions[$questionIndex]"
            validateLessonExercise(question, questionPath, topicIds, questionIds, lessonFormats, issues)
            lessonTopicIds += question.topicId
        }
        setOf("choice", "phrase", "error").filterNot { it in lessonFormats }.forEach { format ->
            issues += CatalogValidationIssue(CatalogIssueCode.MISSING_EXERCISE_FORMAT, "$path.$format")
        }
    }

    val reviewTopics = mutableSetOf<String>()
    val reviewQuestionKeys = mutableSetOf<Pair<String, String>>()
    reviewQuestions.forEachIndexed { index, question ->
        val path = "reviewQuestions[$index]"
        validateQuestion(question, path, topicIds, questionIds, issues)
        reviewTopics += question.topicId
        if (!reviewQuestionKeys.add(question.topicId to question.id)) {
            issues += CatalogValidationIssue(CatalogIssueCode.DUPLICATE_REVIEW_QUESTION, path)
        }
    }
    (lessonTopicIds - reviewTopics).forEach { topicId ->
        issues += CatalogValidationIssue(CatalogIssueCode.MISSING_REVIEW_QUESTION, "reviewQuestions[$topicId]")
    }

    return issues
}

private fun validateLessonExercise(
    exercise: LessonExercise,
    path: String,
    knownTopicIds: Set<String>,
    questionIds: MutableSet<String>,
    formats: MutableSet<String>,
    issues: MutableList<CatalogValidationIssue>,
) {
    if (exercise.id.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_QUESTION_ID, path)
    if (!questionIds.add(exercise.id)) issues += CatalogValidationIssue(CatalogIssueCode.DUPLICATE_QUESTION_ID, path)
    if (exercise.prompt.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_QUESTION_PROMPT, path)
    if (exercise.topicId !in knownTopicIds) issues += CatalogValidationIssue(CatalogIssueCode.UNKNOWN_TOPIC, path)
    if (exercise.explanation.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_EXPLANATION, path)
    when (exercise) {
        is CatalogQuestion -> {
            formats += "choice"
            validateQuestion(exercise, path, knownTopicIds, mutableSetOf(), issues)
        }
        is PhraseBuildingExercise -> {
            formats += "phrase"
            val ids = exercise.pieces.map { it.id }
            if (ids.size < 2 || ids.any(String::isBlank) || ids.distinct().size != ids.size || exercise.pieces.any { it.text.isBlank() } ||
                exercise.correctPieceIds.size != ids.size || exercise.correctPieceIds.distinct().size != ids.size || exercise.correctPieceIds.toSet() != ids.toSet()) {
                issues += CatalogValidationIssue(CatalogIssueCode.INVALID_PHRASE_ORDER, path)
            }
        }
        is ErrorHuntExercise -> {
            formats += "error"
            val ids = exercise.spans.map { it.id }
            if (ids.size < 2 || ids.any(String::isBlank) || ids.distinct().size != ids.size || exercise.spans.any { it.text.isBlank() }) {
                issues += CatalogValidationIssue(CatalogIssueCode.INVALID_ERROR_SPANS, path)
            }
            if (exercise.targetSpanId !in ids || exercise.correction.isBlank()) {
                issues += CatalogValidationIssue(CatalogIssueCode.INVALID_ERROR_TARGET, path)
            }
        }
    }
}

private fun validateQuestion(
    question: CatalogQuestion,
    path: String,
    knownTopicIds: Set<String>,
    questionIds: MutableSet<String>,
    issues: MutableList<CatalogValidationIssue>,
) {
    if (question.id.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_QUESTION_ID, path)
    if (!questionIds.add(question.id)) issues += CatalogValidationIssue(CatalogIssueCode.DUPLICATE_QUESTION_ID, path)
    if (question.prompt.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_QUESTION_PROMPT, path)
    if (question.options.size != 4) issues += CatalogValidationIssue(CatalogIssueCode.INVALID_OPTION_COUNT, path)
    if (question.options.any(String::isBlank)) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_OPTION, path)
    if (question.options.map(String::trim).distinct().size != question.options.size) {
        issues += CatalogValidationIssue(CatalogIssueCode.DUPLICATE_OPTION, path)
    }
    if (question.correctOptionIndex !in question.options.indices) {
        issues += CatalogValidationIssue(CatalogIssueCode.INVALID_CORRECT_OPTION_INDEX, path)
    }
    if (question.topicId !in knownTopicIds) issues += CatalogValidationIssue(CatalogIssueCode.UNKNOWN_TOPIC, path)
    if (question.explanation.isBlank()) issues += CatalogValidationIssue(CatalogIssueCode.BLANK_EXPLANATION, path)
}
