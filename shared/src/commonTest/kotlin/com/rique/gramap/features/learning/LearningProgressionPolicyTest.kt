package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningProgressionPolicy
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Break vectors: no completions, a gap in stored completion IDs, active retry priority, lock checks and XP boundaries. */
class LearningProgressionPolicyTest {
    private val lessons = PilotCatalog.content.lessons

    @Test
    fun firstPhaseIsCurrentAndLaterPilotPhasesAreLocked() {
        val stages = LearningProgressionPolicy.stages(lessons, emptySet(), activeLessonId = null)

        assertEquals(listOf(LessonAvailability.CURRENT, LessonAvailability.LOCKED, LessonAvailability.LOCKED), stages.map { it.availability })
        assertEquals(lessons.first().id, LearningProgressionPolicy.continuationLessonId(stages, null))
    }

    @Test
    fun completingCurrentPhaseUnlocksOnlyItsSuccessor() {
        val stages = LearningProgressionPolicy.stages(lessons, setOf(lessons.first().id), activeLessonId = null)

        assertEquals(
            listOf(LessonAvailability.COMPLETED, LessonAvailability.CURRENT, LessonAvailability.LOCKED),
            stages.map { it.availability },
        )
        assertTrue(LearningProgressionPolicy.canOpen(lessons[1].id, stages))
        assertFalse(LearningProgressionPolicy.canOpen(lessons[2].id, stages))
        assertTrue(LearningProgressionPolicy.canOpen(lessons[0].id, stages))
    }

    @Test
    fun aGapInPersistedCompletionsDoesNotUnlockTheLaterPhase() {
        val stages = LearningProgressionPolicy.stages(lessons, setOf(lessons[1].id), activeLessonId = null)

        assertEquals(LessonAvailability.CURRENT, stages[0].availability)
        assertEquals(LessonAvailability.COMPLETED, stages[1].availability)
        assertEquals(LessonAvailability.LOCKED, stages[2].availability)
        assertFalse(LearningProgressionPolicy.canOpen(lessons[2].id, stages))
    }

    @Test
    fun anInterruptedOrRetriedLessonTakesPriorityForContinue() {
        val stages = LearningProgressionPolicy.stages(lessons, emptySet(), activeLessonId = null)

        assertEquals(lessons[2].id, LearningProgressionPolicy.continuationLessonId(stages, lessons[2].id))
    }

    @Test
    fun levelThresholdsAndExtremeXpDoNotOverflow() {
        assertEquals(1, LearningProgressionPolicy.levelForXp(0))
        assertEquals(1, LearningProgressionPolicy.levelForXp(99))
        assertEquals(2, LearningProgressionPolicy.levelForXp(100))
        assertEquals(1, LearningProgressionPolicy.levelForXp(-1))
        assertEquals(Int.MAX_VALUE, LearningProgressionPolicy.levelForXp(Long.MAX_VALUE))
    }

    @Test
    fun anEmptyPilotHasNoContinuation() {
        val stages = LearningProgressionPolicy.stages(emptyList(), emptySet(), activeLessonId = null)

        assertNull(LearningProgressionPolicy.continuationLessonId(stages, null))
    }
}
