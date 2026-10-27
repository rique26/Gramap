package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.SpacedReviewPolicy
import com.rique.gramap.features.learning.domain.model.SpacedReviewProgress
import kotlinx.datetime.TimeZone
import kotlin.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Casos de quebra: atraso, ausência, reincidência, vencimento no mesmo dia e mudança de fuso/DST. */
class SpacedReviewPolicyTest {
    private val utc = TimeZone.UTC

    @Test
    fun correctAnswersAdvanceThroughOneThreeSevenAndFourteenDayIntervalsThenMaster() {
        val start = Instant.parse("2025-01-01T12:00:00Z").toEpochMilliseconds()
        var schedule = SpacedReviewPolicy.afterIncorrectAnswer(start, utc)
        assertEquals(epoch("2025-01-02T12:00:00Z"), schedule.dueAtEpochMillis)
        assertEquals(0, schedule.intervalIndex)
        assertTrue(schedule.isActive)

        val firstCorrectAt = epoch("2025-01-02T12:00:00Z")
        schedule = SpacedReviewPolicy.answer(schedule.toProgress(), true, firstCorrectAt, utc)
        assertEquals(epoch("2025-01-05T12:00:00Z"), schedule.dueAtEpochMillis)
        assertEquals(1, schedule.consecutiveCorrect)

        val secondCorrectAt = epoch("2025-01-05T12:00:00Z")
        schedule = SpacedReviewPolicy.answer(schedule.toProgress(), true, secondCorrectAt, utc)
        assertEquals(epoch("2025-01-12T12:00:00Z"), schedule.dueAtEpochMillis)

        val thirdCorrectAt = epoch("2025-01-12T12:00:00Z")
        schedule = SpacedReviewPolicy.answer(schedule.toProgress(), true, thirdCorrectAt, utc)
        assertEquals(epoch("2025-01-26T12:00:00Z"), schedule.dueAtEpochMillis)

        schedule = SpacedReviewPolicy.answer(
            schedule.toProgress(),
            isCorrect = true,
            answeredAtEpochMillis = epoch("2025-01-26T12:00:00Z"),
            timeZone = utc,
        )
        assertEquals(4, schedule.consecutiveCorrect)
        assertFalse(schedule.isActive)
    }

    @Test
    fun wrongAnswerRestartsAtOneDayAndDelayedAnswerSchedulesFromResponseTime() {
        val firstDue = SpacedReviewPolicy.afterIncorrectAnswer(epoch("2025-01-01T12:00:00Z"), utc)
        val delayedResponse = epoch("2025-01-20T18:45:00Z")
        val afterDelayedCorrect = SpacedReviewPolicy.answer(
            firstDue.toProgress(),
            isCorrect = true,
            answeredAtEpochMillis = delayedResponse,
            timeZone = utc,
        )
        assertEquals(epoch("2025-01-23T18:45:00Z"), afterDelayedCorrect.dueAtEpochMillis)

        val afterWrong = SpacedReviewPolicy.answer(
            SpacedReviewProgress(intervalIndex = 3, consecutiveCorrect = 3, isActive = true),
            isCorrect = false,
            answeredAtEpochMillis = delayedResponse,
            timeZone = utc,
        )
        assertEquals(epoch("2025-01-21T18:45:00Z"), afterWrong.dueAtEpochMillis)
        assertEquals(0, afterWrong.intervalIndex)
        assertEquals(0, afterWrong.consecutiveCorrect)
        assertTrue(afterWrong.isActive)
    }

    @Test
    fun absenceDoesNotChangeProgressAndAnyTimeTodayCountsAsDue() {
        val afterError = SpacedReviewPolicy.afterIncorrectAnswer(epoch("2025-04-01T12:00:00Z"), utc)
        val nowLateAfterAbsence = epoch("2025-04-20T17:00:00Z")

        assertTrue(SpacedReviewPolicy.isDue(afterError.dueAtEpochMillis, nowLateAfterAbsence, utc))
        assertEquals(0, afterError.consecutiveCorrect)
        assertTrue(afterError.isActive)

        val dueLaterToday = epoch("2025-04-20T23:59:00Z")
        assertTrue(SpacedReviewPolicy.isDue(dueLaterToday, nowLateAfterAbsence, utc))
        assertFalse(SpacedReviewPolicy.isDue(epoch("2025-04-21T00:00:00Z"), nowLateAfterAbsence, utc))
    }

    @Test
    fun calendarDayIntervalPreservesLocalTimeAcrossDaylightSavingChange() {
        val newYork = TimeZone.of("America/New_York")
        val beforeSpringForward = epoch("2025-03-08T17:30:00Z") // 12:30 local time.

        val nextDay = SpacedReviewPolicy.afterIncorrectAnswer(beforeSpringForward, newYork)

        assertEquals(epoch("2025-03-09T16:30:00Z"), nextDay.dueAtEpochMillis)
        assertEquals(
            epoch("2025-03-10T03:59:59.999Z"),
            SpacedReviewPolicy.endOfLocalDayEpochMillis(epoch("2025-03-09T16:30:00Z"), newYork),
        )
    }

    @Test
    fun textCorrectionSelectsOnlyTheFixedReviewedQuestionForItsTopic() {
        val question = SpacedReviewPolicy.fixedQuestionForTopic(
            reviewQuestions = PilotCatalog.content.reviewQuestions,
            topicId = "crase",
        )

        assertNotNull(question)
        assertEquals("crase", question.topicId)
        assertTrue(question.id.startsWith("revisao-"))
        assertNull(SpacedReviewPolicy.fixedQuestionForTopic(PilotCatalog.content.reviewQuestions, "ausente"))
    }

    private fun com.rique.gramap.features.learning.domain.model.SpacedReviewSchedule.toProgress() =
        SpacedReviewProgress(intervalIndex, consecutiveCorrect, isActive)

    private fun epoch(value: String) = Instant.parse(value).toEpochMilliseconds()
}
