package com.rique.gramap.features.learning.domain.model

data class LessonIntroduction(
    val objectiveAndTheory: String,
    val example: String,
)

data class CurriculumPhase(
    val id: String,
    val title: String,
    val lessonIds: List<String>,
    val prerequisitePhaseId: String? = null,
)

data class CurriculumWorld(
    val id: String,
    val title: String,
    val theme: String,
    val schoolYear: Int,
    val phases: List<CurriculumPhase>,
    val isPilot: Boolean = false,
)

const val FOUNDATION_WORLD_ID = "o-alicerce"

internal fun pilotWorld(lessons: List<CurriculumLesson>) = CurriculumWorld(
    id = FOUNDATION_WORLD_ID,
    title = "O Alicerce",
    theme = "Fonética e ortografia",
    schoolYear = 1,
    phases = lessons.mapIndexed { index, lesson ->
        CurriculumPhase(
            id = lesson.id,
            title = lesson.title,
            lessonIds = listOf(lesson.id),
            prerequisitePhaseId = lessons.getOrNull(index - 1)?.id,
        )
    },
    isPilot = true,
)
