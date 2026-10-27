package com.rique.gramap.features.learning

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.rique.gramap.core.data.local.database.AppDatabase
import com.rique.gramap.core.data.local.database.createAppDatabase
import com.rique.gramap.core.data.local.database.entity.LessonProgressEntity
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.EpochMillisClock
import com.rique.gramap.features.learning.data.RoomLearningRepository
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.LessonExercise
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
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
    fun completedProgressWithStaleCursorShowsEveryExerciseAsAnswered() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "gramap-completed-progress-${Random.nextLong().toULong()}.db"
        val database = openDatabase(context, databaseName)
        val lesson = PilotCatalog.content.lessons.first()

        try {
            database.learningProgressDao().saveProgress(
                LessonProgressEntity(
                    lessonId = lesson.id,
                    currentAttemptId = null,
                    currentQuestionIndex = 0,
                    startedAtEpochMillis = null,
                    completedAtEpochMillis = 1_735_689_600_000L,
                    firstCompletionXp = 10,
                ),
            )

            val completedStage = database.learningRepository(MutableEpochMillisClock(1_735_689_600_000L))
                .getHome()
                .successOrThrow()
                .stages
                .first()

            assertEquals(lesson.questions.size, completedStage.answeredQuestions)
            assertEquals(1, completedStage.correctAnswers)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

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
            val firstQuestion = lesson.questions.first() as CatalogQuestion
            val wrongOption = (firstQuestion.correctOptionIndex + 1) % firstQuestion.options.size
            val firstFeedback = repository.submitAnswer(
                lessonId = lesson.id,
                attemptId = started.attemptId,
                questionId = firstQuestion.id,
                answer = LessonAnswer.Choice(wrongOption),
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
                    answer = correctAnswer(question),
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

    @Test
    fun versionOneMigrationPreservesAnswersProgressXpErrorsReviewAndQuota() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "gramap-v1-migration-${Random.nextLong().toULong()}.db"
        val lesson = PilotCatalog.content.lessons.first()
        val attemptId = "${lesson.id}-attempt-v1"
        val firstQuestion = lesson.questions.first() as CatalogQuestion
        val now = 1_735_689_600_000L
        createVersionOneDatabase(context, databaseName, lesson.id, attemptId, firstQuestion.id, firstQuestion.correctOptionIndex, now)

        val database = openDatabase(context, databaseName)
        try {
            val repository = database.learningRepository(MutableEpochMillisClock(now))
            val resumed = repository.openLesson(lesson.id).successOrThrow()
            assertEquals(1, resumed.currentQuestionIndex)
            assertEquals(LessonAnswer.Choice(firstQuestion.correctOptionIndex), resumed.confirmedAnswers.single().answer)
            assertEquals(230L, database.profileDao().getLocalProfile()?.xpTotal)
            assertEquals(attemptId, database.lessonProgressDao().getByLesson(lesson.id)?.currentAttemptId)
            assertEquals("CHOICE", database.learningProgressDao().getAnswers(attemptId).single().answerType)
            assertEquals(firstQuestion.correctOptionIndex.toString(), database.learningProgressDao().getAnswers(attemptId).single().answerPayload)
            assertEquals(1L, database.learningErrorDao().countOccurrencesForTopic("crase"))
            assertEquals(1L, database.learningErrorDao().countReviewItemsForTopic("crase"))
            assertEquals(1L, database.validQuotaUseDao().countForLocalDate(20_076L))
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun openDatabase(context: Context, name: String): AppDatabase = createAppDatabase(
        Room.databaseBuilder<AppDatabase>(context = context, name = name),
    )

    private fun createVersionOneDatabase(
        context: Context,
        name: String,
        lessonId: String,
        attemptId: String,
        questionId: String,
        selectedOptionIndex: Int,
        now: Long,
    ) {
        val old = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)
        old.execSQL("CREATE TABLE user_profiles (id TEXT NOT NULL, displayName TEXT, xpTotal INTEGER NOT NULL, PRIMARY KEY(id))")
        old.execSQL("CREATE TABLE lesson_progress (lessonId TEXT NOT NULL, currentAttemptId TEXT, currentQuestionIndex INTEGER NOT NULL, startedAtEpochMillis INTEGER, completedAtEpochMillis INTEGER, firstCompletionXp INTEGER NOT NULL, PRIMARY KEY(lessonId))")
        old.execSQL("CREATE TABLE answers (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, attemptId TEXT NOT NULL, lessonId TEXT NOT NULL, questionId TEXT NOT NULL, selectedOptionIndex INTEGER NOT NULL, isCorrect INTEGER NOT NULL, answeredAtEpochMillis INTEGER NOT NULL)")
        old.execSQL("CREATE UNIQUE INDEX index_answers_attemptId_questionId ON answers (attemptId, questionId)")
        old.execSQL("CREATE TABLE error_occurrences (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, origin TEXT NOT NULL, lessonId TEXT, questionId TEXT NOT NULL, topicId TEXT NOT NULL, occurredAtEpochMillis INTEGER NOT NULL)")
        old.execSQL("CREATE TABLE review_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, topicId TEXT NOT NULL, fixedReviewQuestionId TEXT NOT NULL, dueAtEpochMillis INTEGER NOT NULL, intervalIndex INTEGER NOT NULL, consecutiveCorrect INTEGER NOT NULL, isActive INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL)")
        old.execSQL("CREATE UNIQUE INDEX index_review_items_topicId_fixedReviewQuestionId ON review_items (topicId, fixedReviewQuestionId)")
        old.execSQL("CREATE TABLE valid_quota_uses (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, localDateEpochDay INTEGER NOT NULL, recordedAtEpochMillis INTEGER NOT NULL)")
        old.execSQL("CREATE INDEX index_valid_quota_uses_localDateEpochDay ON valid_quota_uses (localDateEpochDay)")
        old.execSQL("CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)")
        old.execSQL("INSERT INTO room_master_table (id, identity_hash) VALUES(42, 'd07829ff65066da5309b3a416591d610')")
        old.execSQL("INSERT INTO user_profiles (id, displayName, xpTotal) VALUES('local-profile', 'Lia', 230)")
        old.execSQL("INSERT INTO lesson_progress (lessonId, currentAttemptId, currentQuestionIndex, startedAtEpochMillis, completedAtEpochMillis, firstCompletionXp) VALUES(?, ?, 1, ?, NULL, 0)", arrayOf<Any?>(lessonId, attemptId, now))
        old.execSQL("INSERT INTO answers (attemptId, lessonId, questionId, selectedOptionIndex, isCorrect, answeredAtEpochMillis) VALUES(?, ?, ?, ?, 1, ?)", arrayOf<Any?>(attemptId, lessonId, questionId, selectedOptionIndex, now))
        old.execSQL("INSERT INTO error_occurrences (origin, lessonId, questionId, topicId, occurredAtEpochMillis) VALUES('LESSON', ?, 'revisao-crase-01', 'crase', ?)", arrayOf<Any?>(lessonId, now))
        old.execSQL("INSERT INTO review_items (topicId, fixedReviewQuestionId, dueAtEpochMillis, intervalIndex, consecutiveCorrect, isActive, createdAtEpochMillis, updatedAtEpochMillis) VALUES('crase', 'revisao-crase-01', ?, 0, 0, 1, ?, ?)", arrayOf(now, now, now))
        old.execSQL("INSERT INTO valid_quota_uses (localDateEpochDay, recordedAtEpochMillis) VALUES(20076, ?)", arrayOf(now))
        old.version = 1
        old.close()
    }

    private fun correctAnswer(exercise: LessonExercise): LessonAnswer = when (exercise) {
        is CatalogQuestion -> LessonAnswer.Choice(exercise.correctOptionIndex)
        is PhraseBuildingExercise -> LessonAnswer.Phrase(exercise.correctPieceIds)
        is ErrorHuntExercise -> LessonAnswer.ErrorSpan(exercise.targetSpanId)
    }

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
