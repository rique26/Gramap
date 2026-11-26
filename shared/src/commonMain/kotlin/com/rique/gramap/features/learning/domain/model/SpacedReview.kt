package com.rique.gramap.features.learning.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class SpacedReviewProgress(
    val intervalIndex: Int,
    val consecutiveCorrect: Int,
    val isActive: Boolean,
)

data class SpacedReviewSchedule(
    val intervalIndex: Int,
    val consecutiveCorrect: Int,
    val isActive: Boolean,
    val dueAtEpochMillis: Long,
)

data class SpacedReviewItem(
    val id: Long,
    val topicId: String,
    val topicName: String,
    val question: CatalogQuestion,
    val dueAtEpochMillis: Long,
    val consecutiveCorrect: Int,
)

data class TopicReviewSession(
    val topic: GrammarTopic,
    val questions: List<CatalogQuestion>,
) {
    companion object {
        const val QUESTION_LIMIT = 5
    }
}

data class SpacedReviewAnswerFeedback(
    val isCorrect: Boolean,
    val correctOptionIndex: Int,
    val explanation: String,
)

/** Regras puras do ciclo de revisão, com intervalos em dias locais de calendário. */
object SpacedReviewPolicy {
    const val SESSION_LIMIT = 10
    val intervalDays: List<Int> = listOf(1, 3, 7, 14)

    fun fixedQuestionForTopic(
        reviewQuestions: List<CatalogQuestion>,
        topicId: String,
    ): CatalogQuestion? = reviewQuestions.firstOrNull { it.topicId == topicId }

    fun oldestFirst(items: List<SpacedReviewItem>): List<SpacedReviewItem> =
        items.sortedWith(compareBy<SpacedReviewItem> { it.dueAtEpochMillis }.thenBy { it.id })

    fun afterIncorrectAnswer(answeredAtEpochMillis: Long, timeZone: TimeZone): SpacedReviewSchedule =
        SpacedReviewSchedule(
            intervalIndex = 0,
            consecutiveCorrect = 0,
            isActive = true,
            dueAtEpochMillis = plusLocalDays(answeredAtEpochMillis, intervalDays.first(), timeZone),
        )

    fun answer(
        progress: SpacedReviewProgress,
        isCorrect: Boolean,
        answeredAtEpochMillis: Long,
        timeZone: TimeZone,
    ): SpacedReviewSchedule {
        require(progress.isActive)
        require(progress.intervalIndex in intervalDays.indices)
        require(progress.consecutiveCorrect in 0 until intervalDays.size)

        if (!isCorrect) return afterIncorrectAnswer(answeredAtEpochMillis, timeZone)

        val nextCorrectCount = progress.consecutiveCorrect + 1
        if (nextCorrectCount == intervalDays.size) {
            return SpacedReviewSchedule(
                intervalIndex = intervalDays.size,
                consecutiveCorrect = nextCorrectCount,
                isActive = false,
                dueAtEpochMillis = answeredAtEpochMillis,
            )
        }

        return SpacedReviewSchedule(
            intervalIndex = nextCorrectCount,
            consecutiveCorrect = nextCorrectCount,
            isActive = true,
            dueAtEpochMillis = plusLocalDays(answeredAtEpochMillis, intervalDays[nextCorrectCount], timeZone),
        )
    }

    fun isDue(dueAtEpochMillis: Long, nowEpochMillis: Long, timeZone: TimeZone): Boolean {
        val dueDate = Instant.fromEpochMilliseconds(dueAtEpochMillis).toLocalDateTime(timeZone).date
        val currentDate = Instant.fromEpochMilliseconds(nowEpochMillis).toLocalDateTime(timeZone).date
        return dueDate <= currentDate
    }

    fun endOfLocalDayEpochMillis(nowEpochMillis: Long, timeZone: TimeZone): Long {
        val today = Instant.fromEpochMilliseconds(nowEpochMillis).toLocalDateTime(timeZone).date
        val nextDayStart = LocalDateTime(
            date = today.plus(1, DateTimeUnit.DAY),
            time = LocalTime(hour = 0, minute = 0),
        ).toInstant(timeZone)
        return nextDayStart.toEpochMilliseconds() - 1L
    }

    private fun plusLocalDays(epochMillis: Long, days: Int, timeZone: TimeZone): Long {
        val localDateTime = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(timeZone)
        val nextDateTime = LocalDateTime(
            date = localDateTime.date.plus(days, DateTimeUnit.DAY),
            time = localDateTime.time,
        )
        return nextDateTime.toInstant(timeZone).toEpochMilliseconds()
    }
}
