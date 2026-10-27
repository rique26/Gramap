package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningStatisticsPolicy
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Vetores: perfil sem progresso; IDs concluídos fora do piloto; entradas de erros sem ordem,
 * empatadas, desconhecidas, zeradas e acima do limite de Int; XP negativo.
 */
class LearningStatisticsPolicyTest {
    @Test
    fun emptyProfileUsesThePilotDenominatorAndHasAnEmptyErrorState() {
        val statistics = LearningStatisticsPolicy.build(
            catalog = PilotCatalog.content,
            completedLessonIds = emptySet(),
            xpTotal = 0,
            errorOccurrencesByTopic = emptyMap(),
        )

        assertEquals(0, statistics.completedLessons)
        assertEquals(PilotCatalog.content.lessons.size, statistics.totalLessons)
        assertEquals(0, statistics.completionPercent)
        assertEquals(0L, statistics.xpTotal)
        assertEquals(emptyList(), statistics.topicsWithErrors)
    }

    @Test
    fun countsOnlyCompletedPilotLessonsAndKeepsPercentageWithinRange() {
        val pilotLesson = PilotCatalog.content.lessons.first()
        val statistics = LearningStatisticsPolicy.build(
            catalog = PilotCatalog.content,
            completedLessonIds = setOf(pilotLesson.id, "future-lesson"),
            xpTotal = 30,
            errorOccurrencesByTopic = emptyMap(),
        )

        assertEquals(1, statistics.completedLessons)
        assertEquals(3, statistics.totalLessons)
        assertEquals(33, statistics.completionPercent)
        assertEquals(30L, statistics.xpTotal)
    }

    @Test
    fun ordersRepeatedErrorOccurrencesByCountThenTopicName() {
        val counts = mapOf(
            "crase" to 2L,
            "acentuacao" to 4L,
            "concordancia-verbal" to 2L,
            "desconhecido" to 20L,
        )
        val statistics = LearningStatisticsPolicy.build(
            catalog = PilotCatalog.content,
            completedLessonIds = emptySet(),
            xpTotal = -1,
            errorOccurrencesByTopic = counts,
        )

        assertEquals(
            listOf("acentuacao", "concordancia-verbal", "crase"),
            statistics.topicsWithErrors.map { it.topicId },
        )
        assertEquals(listOf(4, 2, 2), statistics.topicsWithErrors.map { it.occurrenceCount })
        assertEquals(0L, statistics.xpTotal)
    }

    @Test
    fun capsDatabaseOccurrenceCountsWithoutWrapping() {
        val statistics = LearningStatisticsPolicy.build(
            catalog = PilotCatalog.content,
            completedLessonIds = emptySet(),
            xpTotal = 0,
            errorOccurrencesByTopic = mapOf("acentuacao" to Long.MAX_VALUE),
        )

        assertEquals(Int.MAX_VALUE, statistics.topicsWithErrors.single().occurrenceCount)
    }
}
