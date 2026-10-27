package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.SpacedReviewItem
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionAction
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Verifica fila inteira, limite da sessão, feedback imutável e conclusão sem misturar lições novas. */
@OptIn(ExperimentalCoroutinesApi::class)
class SpacedReviewViewModelTest {
    @Test
    fun queueShowsAllDueItemsAndSessionConsumesOnlyTheTenOldest() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeSpacedReviewRepository((0 until 12).map(::reviewItem).reversed())
            val queue = SpacedReviewQueueViewModel(repository)
            val session = SpacedReviewSessionViewModel(repository)

            assertEquals(12, queue.state.value.dueCount)
            assertEquals((0L until 12L).toList(), queue.state.value.items.map { it.id })
            assertEquals((0L until 10L).toList(), session.state.value.items.map { it.id })

            repeat(10) {
                val current = session.state.value.currentItem!!
                val correctIndex = repository.dueItems.first { it.id == current.id }.question.correctOptionIndex
                session.onAction(SpacedReviewSessionAction.SelectOption(correctIndex))
                session.onAction(SpacedReviewSessionAction.ConfirmAnswer)
                assertTrue(session.state.value.feedback?.isCorrect == true)
                session.onAction(SpacedReviewSessionAction.Continue)
            }

            assertTrue(session.state.value.isComplete)
            assertEquals((10L..11L).toList(), repository.dueItems.map { it.id }.sorted())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun wrongAnswerShowsFixedQuestionFeedbackAndCannotBeChangedAfterConfirmation() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val item = reviewItem(1)
            val repository = FakeSpacedReviewRepository(listOf(item))
            val viewModel = SpacedReviewSessionViewModel(repository)
            val wrongIndex = (item.question.correctOptionIndex + 1) % item.question.options.size

            viewModel.onAction(SpacedReviewSessionAction.SelectOption(wrongIndex))
            viewModel.onAction(SpacedReviewSessionAction.ConfirmAnswer)
            val feedback = assertNotNull(viewModel.state.value.feedback)
            assertFalse(feedback.isCorrect)
            assertEquals(item.question.correctOptionIndex, feedback.correctOptionIndex)
            assertEquals(item.question.explanation, feedback.explanation)

            viewModel.onAction(SpacedReviewSessionAction.SelectOption(item.question.correctOptionIndex))
            assertEquals(wrongIndex, viewModel.state.value.selectedOptionIndex)
            viewModel.onAction(SpacedReviewSessionAction.Continue)
            assertTrue(viewModel.state.value.isComplete)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun reviewItem(index: Int): SpacedReviewItem {
        val source = PilotCatalog.content.reviewQuestions[index % PilotCatalog.content.reviewQuestions.size]
        return SpacedReviewItem(
            id = index.toLong(),
            topicId = source.topicId,
            topicName = PilotCatalog.content.topics.first { it.id == source.topicId }.name,
            question = source.copy(id = "${source.id}-session-$index"),
            dueAtEpochMillis = index.toLong(),
            consecutiveCorrect = 0,
        )
    }
}
