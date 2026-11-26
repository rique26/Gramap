package com.rique.gramap.features.learning.presentation.model

import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.model.PhaseStage
import com.rique.gramap.features.learning.domain.model.WorldStage

data class WorldProgressUi(
    val id: String,
    val title: String,
    val theme: String,
    val completedPhases: Int,
    val totalPhases: Int,
    val isPilot: Boolean,
)

data class PhaseUi(
    val id: String,
    val title: String,
    val lessons: List<LessonStageUi>,
    val availability: LessonAvailability,
    val blockingPhaseTitle: String?,
) {
    val completedLessons: Int = lessons.count { it.availability == LessonAvailability.COMPLETED }
}

fun WorldStage.toProgressUi() = WorldProgressUi(
    world.id,
    world.title,
    world.theme,
    phases.count { it.availability == LessonAvailability.COMPLETED },
    phases.size,
    world.isPilot,
)

fun PhaseStage.toUi() = PhaseUi(
    phase.id,
    phase.title,
    lessons.map { it.toUi() },
    availability,
    blockingPhaseTitle,
)
