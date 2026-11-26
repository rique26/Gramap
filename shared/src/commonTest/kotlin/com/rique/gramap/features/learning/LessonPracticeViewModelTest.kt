package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.core.domain.map
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.LessonExercise
import com.rique.gramap.features.learning.domain.model.LessonIntroduction
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Break vectors: no selection, invalid index, wrong/correct feedback, answer lock, immediate process death,
 * resume position, incomplete result, repeat completion, and XP duplication.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonPracticeViewModelTest {
    @Test
    fun consultationKeepsTheFeedbackAndResumingSkipsTheIntroduction() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val store = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val repository = object : LearningRepository by store {
                override suspend fun openLesson(lessonId: String) = store.openLesson(lessonId).map { session ->
                    session.copy(lesson = session.lesson.copy(
                        introduction = LessonIntroduction("Objetivo e teoria de teste", "Exemplo de teste"),
                    ))
                }
            }
            val viewModel = LessonPracticeViewModel(repository, lesson.id)
            assertTrue(viewModel.state.value.showingIntroduction)

            viewModel.onAction(LessonPracticeAction.ShowPractice)
            val question = lesson.questions.first() as CatalogQuestion
            viewModel.onAction(LessonPracticeAction.SelectOption(question.correctOptionIndex))
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            val feedback = viewModel.state.value.feedback
            assertTrue(feedback?.isCorrect == true)

            viewModel.onAction(LessonPracticeAction.ShowIntroduction)
            viewModel.onAction(LessonPracticeAction.Continue)
            assertEquals(0, viewModel.state.value.questionIndex)
            assertEquals(feedback, viewModel.state.value.feedback)

            val resumed = LessonPracticeViewModel(repository, lesson.id)
            assertFalse(resumed.state.value.showingIntroduction)
            assertEquals(1, resumed.state.value.questionIndex)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun selectionMustBeConfirmedAndCannotChangeAfterFeedback() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val viewModel = LessonPracticeViewModel(repository, lesson.id)
            val firstQuestion = lesson.questions.first() as CatalogQuestion

            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            assertNull(viewModel.state.value.feedback)
            viewModel.onAction(LessonPracticeAction.SelectOption(99))
            assertNull(viewModel.state.value.selectedAnswer)

            viewModel.onAction(LessonPracticeAction.SelectOption(firstQuestion.correctOptionIndex))
            assertNull(viewModel.state.value.feedback)
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            val confirmed = viewModel.state.value.feedback
            assertTrue(confirmed?.isCorrect == true)

            viewModel.onAction(LessonPracticeAction.SelectOption((firstQuestion.correctOptionIndex + 1) % firstQuestion.options.size))
            assertEquals(confirmed, viewModel.state.value.feedback)
            assertEquals(LessonAnswer.Choice(firstQuestion.correctOptionIndex), viewModel.state.value.selectedAnswer)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun wrongAnswerShowsCorrectionAndAllowsMovingToTheNextQuestion() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val viewModel = LessonPracticeViewModel(repository, lesson.id)
            val question = lesson.questions.first() as CatalogQuestion
            val wrongIndex = (question.correctOptionIndex + 1) % question.options.size

            viewModel.onAction(LessonPracticeAction.SelectOption(wrongIndex))
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)

            assertFalse(viewModel.state.value.feedback!!.isCorrect)
            assertEquals(question.options[question.correctOptionIndex], viewModel.state.value.feedback!!.correctAnswer)
            assertEquals(question.explanation, viewModel.state.value.feedback!!.explanation)
            viewModel.onAction(LessonPracticeAction.Continue)
            assertEquals(1, viewModel.state.value.questionIndex)
            assertNull(viewModel.state.value.feedback)
            assertNull(viewModel.state.value.selectedAnswer)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun interruptedAttemptResumesAtNextUnansweredQuestionAndProducesTheResult() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val firstViewModel = LessonPracticeViewModel(repository, lesson.id)
            answerCorrectAndContinue(firstViewModel, lesson.questions.first())

            val resumed = LessonPracticeViewModel(repository, lesson.id)
            assertEquals(1, resumed.state.value.questionIndex)
            assertEquals(1, resumed.state.value.session?.confirmedAnswers?.size)

            while (resumed.state.value.result == null) {
                val index = resumed.state.value.questionIndex
                val question = lesson.questions[index]
                answerCorrectAndContinue(resumed, question)
            }
            val result = resumed.state.value.result!!
            assertEquals(lesson.questions.size, result.correctAnswers)
            assertEquals(0, result.incorrectAnswers)
            assertEquals(lesson.questions.size * 10L, result.xpAwarded)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun closingImmediatelyAfterConfirmationResumesAtTheNextUnansweredQuestion() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val beforeClose = LessonPracticeViewModel(repository, lesson.id)
            val answeredQuestion = lesson.questions.first() as CatalogQuestion

            beforeClose.onAction(LessonPracticeAction.SelectOption(answeredQuestion.correctOptionIndex))
            beforeClose.onAction(LessonPracticeAction.ConfirmAnswer)
            assertTrue(beforeClose.state.value.feedback?.isCorrect == true)

            val afterReopen = LessonPracticeViewModel(repository, lesson.id)

            assertEquals(1, afterReopen.state.value.questionIndex)
            assertEquals(1, afterReopen.state.value.session?.confirmedAnswers?.size)
            assertNull(afterReopen.state.value.feedback)
            assertNull(afterReopen.state.value.error)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun repeatingACompletedLessonDoesNotIncreaseXpAgain() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val firstAttempt = LessonPracticeViewModel(repository, lesson.id)
            finishWithAllCorrectAnswers(firstAttempt, lesson)
            val firstResult = firstAttempt.state.value.result!!

            assertEquals(lesson.questions.size * 10L, firstResult.xpAwarded)

            val repeatedAttempt = LessonPracticeViewModel(repository, lesson.id)
            finishWithAllCorrectAnswers(repeatedAttempt, lesson)
            val repeatedResult = repeatedAttempt.state.value.result!!

            assertEquals(0L, repeatedResult.xpAwarded)
            assertEquals(firstResult.xpTotal, repeatedResult.xpTotal)
            val home = repository.getHome()
            assertTrue(home is Result.Success)
            assertEquals(firstResult.xpTotal, home.data.profile?.xpTotal)
            val statistics = repository.getStatistics()
            assertTrue(statistics is Result.Success)
            assertEquals(home.data.profile?.xpTotal, statistics.data.xpTotal)
            assertEquals(1, statistics.data.completedLessons)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun phrasePiecesCanBeRemovedBeforeConfirmationAndFreezeAfterFeedback() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val viewModel = LessonPracticeViewModel(repository, lesson.id)
            val phraseIndex = lesson.questions.indexOfFirst { it is PhraseBuildingExercise }
            repeat(phraseIndex) { answerCorrectAndContinue(viewModel, lesson.questions[viewModel.state.value.questionIndex]) }
            val phrase = lesson.questions[viewModel.state.value.questionIndex] as PhraseBuildingExercise

            phrase.correctPieceIds.forEach { viewModel.onAction(LessonPracticeAction.TogglePhrasePiece(it)) }
            viewModel.onAction(LessonPracticeAction.TogglePhrasePiece(phrase.correctPieceIds.first()))
            assertEquals(phrase.correctPieceIds.drop(1), (viewModel.state.value.selectedAnswer as LessonAnswer.Phrase).pieceIds)
            phrase.correctPieceIds.drop(1).forEach { viewModel.onAction(LessonPracticeAction.TogglePhrasePiece(it)) }
            phrase.correctPieceIds.forEach { viewModel.onAction(LessonPracticeAction.TogglePhrasePiece(it)) }
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            val feedback = viewModel.state.value.feedback

            assertTrue(feedback?.isCorrect == true)
            viewModel.onAction(LessonPracticeAction.TogglePhrasePiece(phrase.correctPieceIds.first()))
            assertEquals(feedback, viewModel.state.value.feedback)
            assertEquals(phrase.correctPieceIds, (viewModel.state.value.selectedAnswer as LessonAnswer.Phrase).pieceIds)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun errorHuntShowsCorrectionForWrongSpanAndFreezesTheConfirmedSelection() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val viewModel = LessonPracticeViewModel(repository, lesson.id)
            val huntIndex = lesson.questions.indexOfFirst { it is ErrorHuntExercise }
            repeat(huntIndex) { answerCorrectAndContinue(viewModel, lesson.questions[viewModel.state.value.questionIndex]) }
            val hunt = lesson.questions[viewModel.state.value.questionIndex] as ErrorHuntExercise
            val wrongSpan = hunt.spans.first { it.id != hunt.targetSpanId }

            viewModel.onAction(LessonPracticeAction.SelectErrorSpan(wrongSpan.id))
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            val feedback = viewModel.state.value.feedback
            assertFalse(feedback!!.isCorrect)
            assertEquals(hunt.correction, feedback.correctAnswer)
            viewModel.onAction(LessonPracticeAction.SelectErrorSpan(hunt.targetSpanId))
            assertEquals(feedback, viewModel.state.value.feedback)
            assertEquals(LessonAnswer.ErrorSpan(wrongSpan.id), viewModel.state.value.selectedAnswer)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private suspend fun startedRepository(): FakeLearningRepository = FakeLearningRepository().also {
        it.startProfile(null)
    }

    private fun answerCorrectAndContinue(viewModel: LessonPracticeViewModel, exercise: LessonExercise) {
        when (exercise) {
            is CatalogQuestion -> viewModel.onAction(LessonPracticeAction.SelectOption(exercise.correctOptionIndex))
            is PhraseBuildingExercise -> exercise.correctPieceIds.forEach { viewModel.onAction(LessonPracticeAction.TogglePhrasePiece(it)) }
            is ErrorHuntExercise -> viewModel.onAction(LessonPracticeAction.SelectErrorSpan(exercise.targetSpanId))
        }
        viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
        viewModel.onAction(LessonPracticeAction.Continue)
    }

    private fun finishWithAllCorrectAnswers(
        viewModel: LessonPracticeViewModel,
        lesson: com.rique.gramap.features.learning.domain.model.CurriculumLesson,
    ) {
        repeat(lesson.questions.size) {
            if (viewModel.state.value.result == null) {
                val question = lesson.questions.getOrNull(viewModel.state.value.questionIndex)
                if (question != null) {
                    answerCorrectAndContinue(viewModel, question)
                }
            }
        }
    }
}
