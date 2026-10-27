package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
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
    fun selectionMustBeConfirmedAndCannotChangeAfterFeedback() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = startedRepository()
            val lesson = PilotCatalog.content.lessons.first()
            val viewModel = LessonPracticeViewModel(repository, lesson.id)
            val firstQuestion = lesson.questions.first()

            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            assertNull(viewModel.state.value.feedback)
            viewModel.onAction(LessonPracticeAction.SelectOption(99))
            assertNull(viewModel.state.value.selectedOptionIndex)

            viewModel.onAction(LessonPracticeAction.SelectOption(firstQuestion.correctOptionIndex))
            assertNull(viewModel.state.value.feedback)
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
            val confirmed = viewModel.state.value.feedback
            assertTrue(confirmed?.isCorrect == true)

            viewModel.onAction(LessonPracticeAction.SelectOption((firstQuestion.correctOptionIndex + 1) % firstQuestion.options.size))
            assertEquals(confirmed, viewModel.state.value.feedback)
            assertEquals(firstQuestion.correctOptionIndex, viewModel.state.value.selectedOptionIndex)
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
            val question = lesson.questions.first()
            val wrongIndex = (question.correctOptionIndex + 1) % question.options.size

            viewModel.onAction(LessonPracticeAction.SelectOption(wrongIndex))
            viewModel.onAction(LessonPracticeAction.ConfirmAnswer)

            assertFalse(viewModel.state.value.feedback!!.isCorrect)
            assertEquals(question.correctOptionIndex, viewModel.state.value.feedback!!.correctOptionIndex)
            assertEquals(question.explanation, viewModel.state.value.feedback!!.explanation)
            viewModel.onAction(LessonPracticeAction.Continue)
            assertEquals(1, viewModel.state.value.questionIndex)
            assertNull(viewModel.state.value.feedback)
            assertNull(viewModel.state.value.selectedOptionIndex)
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
            answerAndContinue(firstViewModel, lesson.questions.first().correctOptionIndex)

            val resumed = LessonPracticeViewModel(repository, lesson.id)
            assertEquals(1, resumed.state.value.questionIndex)
            assertEquals(1, resumed.state.value.session?.confirmedAnswers?.size)

            while (resumed.state.value.result == null) {
                val index = resumed.state.value.questionIndex
                val question = lesson.questions[index]
                resumed.onAction(LessonPracticeAction.SelectOption(question.correctOptionIndex))
                resumed.onAction(LessonPracticeAction.ConfirmAnswer)
                resumed.onAction(LessonPracticeAction.Continue)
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
            val answeredQuestion = lesson.questions.first()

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

    private suspend fun startedRepository(): FakeLearningRepository = FakeLearningRepository().also {
        it.startProfile(null)
    }

    private fun answerAndContinue(viewModel: LessonPracticeViewModel, optionIndex: Int) {
        viewModel.onAction(LessonPracticeAction.SelectOption(optionIndex))
        viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
        viewModel.onAction(LessonPracticeAction.Continue)
    }

    private fun finishWithAllCorrectAnswers(
        viewModel: LessonPracticeViewModel,
        lesson: com.rique.gramap.features.learning.domain.model.PilotLesson,
    ) {
        repeat(lesson.questions.size) {
            if (viewModel.state.value.result == null) {
                val question = lesson.questions.getOrNull(viewModel.state.value.questionIndex)
                if (question != null) {
                    viewModel.onAction(LessonPracticeAction.SelectOption(question.correctOptionIndex))
                    viewModel.onAction(LessonPracticeAction.ConfirmAnswer)
                    viewModel.onAction(LessonPracticeAction.Continue)
                }
            }
        }
    }
}
