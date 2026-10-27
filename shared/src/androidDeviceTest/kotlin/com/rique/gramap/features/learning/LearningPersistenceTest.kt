package com.rique.gramap.features.learning

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.rique.gramap.core.data.local.database.AppDatabase
import com.rique.gramap.core.data.local.database.createAppDatabase
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.EpochMillisClock
import com.rique.gramap.features.learning.data.RoomLearningRepository
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningError
import kotlinx.coroutines.runBlocking
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Integração Room: resposta confirmada, perfil/XP, ocorrências e revisão sobrevivem à reabertura do banco. */
class LearningPersistenceTest {
    @Test
    fun progressAndDueReviewSurviveClosingAndReopeningRoom() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "gramap-persistence-${Random.nextLong().toULong()}.db"
        val clock = MutableEpochMillisClock(value = 1_735_689_600_000L)
        var database = openDatabase(context, databaseName)

        try {
            var repository = database.learningRepository(clock)
            assertEquals(Unit, repository.startProfile("Lia").successOrThrow())

            val lesson = PilotCatalog.content.lessons.first()
            val started = repository.openLesson(lesson.id).successOrThrow()
            val firstQuestion = lesson.questions.first()
            val wrongOption = (firstQuestion.correctOptionIndex + 1) % firstQuestion.options.size
            val firstFeedback = repository.submitAnswer(
                lessonId = lesson.id,
                attemptId = started.attemptId,
                questionId = firstQuestion.id,
                selectedOptionIndex = wrongOption,
            ).successOrThrow()
            assertFalse(firstFeedback.isCorrect)

            database.close()
            database = openDatabase(context, databaseName)
            repository = database.learningRepository(clock)

            val resumed = repository.openLesson(lesson.id).successOrThrow()
            assertEquals(1, resumed.currentQuestionIndex)
            assertEquals(1, resumed.confirmedAnswers.size)
            assertFalse(resumed.confirmedAnswers.single().isCorrect)

            lesson.questions.drop(1).forEach { question ->
                repository.submitAnswer(
                    lessonId = lesson.id,
                    attemptId = resumed.attemptId,
                    questionId = question.id,
                    selectedOptionIndex = question.correctOptionIndex,
                ).successOrThrow()
            }
            val result = repository.completeLesson(lesson.id, resumed.attemptId).successOrThrow()
            assertEquals((lesson.questions.size - 1) * 10L, result.xpAwarded)

            database.close()
            database = openDatabase(context, databaseName)
            repository = database.learningRepository(clock)

            val home = repository.getHome().successOrThrow()
            val statistics = repository.getStatistics().successOrThrow()
            assertEquals(result.xpTotal, home.profile?.xpTotal)
            assertEquals(home.profile?.xpTotal, statistics.xpTotal)
            assertEquals(1, statistics.completedLessons)
            assertEquals(1, statistics.topicsWithErrors.single().occurrenceCount)

            // The scheduled item remains local and becomes visible when its one-day due date passes.
            clock.value += 2L * DAY_MILLIS
            val dueItems = repository.getDueReviewItems().successOrThrow()
            assertEquals(1, dueItems.size)
            assertEquals(firstQuestion.topicId, dueItems.single().topicId)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun openDatabase(context: Context, name: String): AppDatabase = createAppDatabase(
        Room.databaseBuilder<AppDatabase>(context = context, name = name),
    )

    private fun AppDatabase.learningRepository(clock: EpochMillisClock) = RoomLearningRepository(
        dao = learningProgressDao(),
        reviewDao = learningErrorDao(),
        catalog = PilotCatalog.content,
        clock = clock,
    )

    private fun <T> Result<T, LearningError>.successOrThrow(): T = when (this) {
        is Result.Success -> data
        is Result.Failure -> error("Unexpected learning failure: $error")
    }

    private class MutableEpochMillisClock(var value: Long) : EpochMillisClock {
        override fun now(): Long = value
    }

    private companion object {
        const val DAY_MILLIS = 24L * 60L * 60L * 1_000L
    }
}
