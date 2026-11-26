package com.rique.gramap.features.learning.presentation.model

import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.model.LessonStage

/** Presentation model shared by learning screens that display pilot progression. */
data class LessonStageUi(
    val id: String,
    val title: String,
    val theme: String,
    val availability: LessonAvailability,
    val correctAnswers: Int,
    val answeredQuestions: Int,
    val totalQuestions: Int,
)

fun LessonStage.toUi() = LessonStageUi(
    id = lesson.id,
    title = lesson.title,
    theme = lesson.theme,
    availability = availability,
    correctAnswers = correctAnswers,
    answeredQuestions = answeredQuestions,
    totalQuestions = lesson.questions.size,
)
