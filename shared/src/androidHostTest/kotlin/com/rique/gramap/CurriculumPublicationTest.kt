package com.rique.gramap

import com.rique.gramap.features.learning.data.catalog.ChoiceContent
import com.rique.gramap.features.learning.data.catalog.CurriculumBatch
import com.rique.gramap.features.learning.data.catalog.CurriculumManifest
import com.rique.gramap.features.learning.data.catalog.EditorialApproval
import com.rique.gramap.features.learning.data.catalog.curriculumJson
import com.rique.gramap.features.learning.data.catalog.toCatalog
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.model.LearningProgressionPolicy
import com.rique.gramap.features.learning.domain.model.LearningStatisticsPolicy
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import java.io.File
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CurriculumPublicationTest {
    private val draft = readManifest("../docs/curriculo/lotes/o-alicerce-v1.rascunho.json")
    private val draftBatch = draft.batches.single()

    @Test
    fun bundledManifestAcceptsOnlyPublishableBatches() {
        val release = readManifest("src/commonMain/composeResources/files/curriculum/release.json")
        release.toCatalog()

        val publishedBatch = release.batches.single { it.id == draftBatch.id && it.version == draftBatch.version }
        assertEquals(draftBatch, publishedBatch.copy(approval = null))
        assertNotNull(publishedBatch.approval)
        val phases = publishedBatch.world.phases
        val lessons = phases.flatMap { it.lessons }
        assertEquals(9, phases.size)
        assertEquals(27, lessons.size)
        assertEquals(162, lessons.sumOf { it.practice.size })
        assertEquals(27, lessons.map { it.review.id }.distinct().size)
    }

    @Test
    fun draftIsRejectedWithoutReviewAndCompleteInASimulatedPublication() {
        val error = assertFailsWith<IllegalArgumentException> { draft.toCatalog() }
        assertTrue(error.message.orEmpty().contains("sem aprovação editorial"))

        val catalog = simulatedRelease().toCatalog()
        assertEquals(9, catalog.worlds.single().phases.size)
        assertEquals(27, catalog.lessons.size)
        assertEquals(162, catalog.lessons.sumOf { it.questions.size })
        assertEquals(27, catalog.lessons.mapNotNull { it.reviewQuestionId }.distinct().size)
        assertTrue(catalog.lessons.all { it.introduction != null })
        assertTrue(catalog.lessons.any { lesson -> lesson.questions.all { it is CatalogQuestion } })
        assertEquals(1, catalog.lessons.flatMap { it.questions }.filterIsInstance<PhraseBuildingExercise>().size)
        assertEquals(1, catalog.lessons.flatMap { it.questions }.filterIsInstance<ErrorHuntExercise>().size)

        val legacy = assertNotNull(catalog.lessonVersion("alicerce-acentuacao", 1))
        val published = assertNotNull(catalog.publishedLesson(legacy.id))
        assertEquals(2, published.version)
        assertEquals("acentuacao-01", legacy.questions.first().id)
        assertEquals("revisao-acentuacao-01", catalog.practiceReview(legacy, legacy.questions.first())?.id)
        assertEquals(published.reviewQuestionId, catalog.practiceReview(published, published.questions.first())?.id)
        assertEquals("revisao-acentuacao-01", catalog.preferredReview("acentuacao")?.id)
    }

    @Test
    fun validatorRejectsMissingReferenceDuplicateChoiceInvalidAnswerAndIncompletePhase() {
        val release = simulatedRelease()
        val batch = release.batches.single()
        val phase = batch.world.phases.first()
        val lesson = phase.lessons.first()
        val question = lesson.practice.first() as ChoiceContent

        val invalidLessons = listOf(
            lesson.copy(reviewQuestionId = "inexistente") to "revisão ausente",
            lesson.copy(practice = listOf(question.copy(options = List(4) { "A" })) + lesson.practice.drop(1)) to
                "DUPLICATE_OPTION",
            lesson.copy(practice = listOf(question.copy(correctOptionIndex = 4)) + lesson.practice.drop(1)) to
                "INVALID_CORRECT_OPTION_INDEX",
        )
        val invalidPhases = invalidLessons.map { (bad, diagnostic) ->
            phase.copy(lessons = listOf(bad) + phase.lessons.drop(1)) to diagnostic
        } + listOf(
            phase.copy(lessons = phase.lessons.dropLast(1)) to "fase incompleta",
            phase.copy(prerequisitePhaseId = "inexistente") to "pré-requisito inválido",
        )
        for ((invalidPhase, diagnostic) in invalidPhases) {
            val invalidBatch = batch.copy(world = batch.world.copy(phases = listOf(invalidPhase) + batch.world.phases.drop(1)))
            val error = assertFailsWith<IllegalArgumentException> { release.copy(batches = listOf(invalidBatch)).toCatalog() }
            assertTrue(error.message.orEmpty().contains(diagnostic), error.message)
        }
    }

    @Test
    fun partialPilotDoesNotUnlockSkippedLessonsAndKeepsStatisticsAndPendingAttempt() {
        val catalog = simulatedRelease().toCatalog()
        val completed = setOf("alicerce-acentuacao", "alicerce-crase")
        val pending = "alicerce-concordancia-verbal"
        val stages = LearningProgressionPolicy.stages(catalog.lessons, completed, pending)
        val world = LearningProgressionPolicy.worldStages(catalog.worlds, stages).single()

        assertEquals(pending, LearningProgressionPolicy.continuationLessonId(stages, pending))
        assertEquals(LessonAvailability.CURRENT, world.phases.first().availability)
        assertEquals(LessonAvailability.LOCKED, world.phases[3].availability)
        assertEquals(LessonAvailability.COMPLETED, world.phases[3].lessons[2].availability)
        assertFalse(LearningProgressionPolicy.canOpen(world.phases[3].lessons.first().lesson.id, stages, listOf(world)))
        assertFalse(LearningProgressionPolicy.canOpen("alicerce-acentuacao", stages, listOf(world)))
        val statistics = LearningStatisticsPolicy.build(catalog, completed, 80, emptyMap())
        assertEquals(1, statistics.completedLessons)
        assertEquals(27, statistics.totalLessons)
        assertEquals(80L, statistics.xpTotal)
        assertEquals(listOf("Crase em situações comuns"), statistics.pilotHistory)
    }

    @Test
    fun continuesAcrossPhasesAndWorldsAndUsesTheExpandedStatisticsDenominator() {
        val release = readManifest("src/commonMain/composeResources/files/curriculum/release.json")
        val firstRelease = release.copy(batches = release.batches.filter { it.id == draftBatch.id }).toCatalog()
        val secondBatch = readManifest("../docs/curriculo/lotes/o-imperio-das-palavras-v1.rascunho.json").batches.single()
        val publishedBatch = release.batches.single { it.id == secondBatch.id && it.version == secondBatch.version }
        assertEquals(secondBatch, publishedBatch.copy(approval = null))
        val pendingRelease = release.copy(batches = release.batches.map { if (it == publishedBatch) secondBatch else it })
        val rejected = assertFailsWith<IllegalArgumentException> { pendingRelease.toCatalog() }
        assertTrue(rejected.message.orEmpty().contains("o-imperio-das-palavras: lote sem aprovação editorial"))

        val expanded = release.toCatalog()
        val alicerce = firstRelease.worlds.single()
        val nextWorld = expanded.worlds.single { it.id == secondBatch.id }
        val nextPhase = nextWorld.phases.first()
        val nextLessonIds = nextWorld.phases.flatMap { it.lessonIds }.toSet()
        val nextLessons = expanded.lessons.filter { it.id in nextLessonIds }
        assertEquals(alicerce.phases.last().id, nextPhase.prerequisitePhaseId)
        assertEquals(10, nextWorld.phases.size)
        assertEquals(30, nextLessons.size)
        assertEquals(180, nextLessons.sumOf { it.questions.size })
        assertEquals(30, nextLessons.mapNotNull { it.reviewQuestionId }.distinct().size)
        assertEquals(1, nextLessons.flatMap { it.questions }.filterIsInstance<PhraseBuildingExercise>().size)
        val completedFirstPhase = alicerce.phases.first().lessonIds.toSet()
        val completedAlicerce = firstRelease.lessons.mapTo(mutableSetOf()) { it.id }

        fun continuation(completed: Set<String>): String? {
            val stages = LearningProgressionPolicy.stages(expanded.lessons, completed, null)
            return LearningProgressionPolicy.continuationLessonId(stages, null)
        }
        val firstTwo = completedFirstPhase - alicerce.phases.first().lessonIds.last()
        assertEquals(alicerce.phases.first().lessonIds.last(), continuation(firstTwo))
        assertEquals(alicerce.phases[1].lessonIds.first(), continuation(completedFirstPhase))
        val lastAlicerceLesson = alicerce.phases.last().lessonIds.last()
        assertEquals(lastAlicerceLesson, continuation(completedAlicerce - lastAlicerceLesson))
        assertEquals(nextPhase.lessonIds.first(), continuation(completedAlicerce))

        val before = LearningStatisticsPolicy.build(firstRelease, completedAlicerce, 80, emptyMap())
        val after = LearningStatisticsPolicy.build(expanded, completedAlicerce, 80, emptyMap())
        assertEquals(before.completedLessons, after.completedLessons)
        assertEquals(before.xpTotal, after.xpTotal)
        assertEquals(100, before.completionPercent)
        assertEquals(57, after.totalLessons)
        assertEquals(47, after.completionPercent)
    }

    private fun simulatedRelease() = draft.copy(batches = listOf(draftBatch.withTestApproval()))

    private fun CurriculumBatch.withTestApproval() = copy(
        approval = EditorialApproval(
            version = version,
            author = "Autoria de teste",
            reviewer = "Revisão de teste",
            approver = "Aprovação de teste",
            date = LocalDate(2026, 1, 1),
            references = listOf("Referência de teste"),
        ),
    )

    private fun readManifest(path: String) = curriculumJson.decodeFromString<CurriculumManifest>(File(path).readText())
}
