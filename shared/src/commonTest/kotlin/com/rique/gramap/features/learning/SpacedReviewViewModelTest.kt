package com.rique.gramap.features.learning

import androidx.lifecycle.SavedStateHandle
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.TopicReviewSession
import com.rique.gramap.features.learning.presentation.model.ReviewCategory
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewQuestionKey
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsAction
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsViewModel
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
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
            assertEquals((0L until 10L).toList(), session.state.value.items.map { (it.key as ReviewQuestionKey.Scheduled).itemId })

            repeat(10) {
                val current = session.state.value.currentItem!!
                val correctIndex = repository.dueItems.first { it.id == (current.key as ReviewQuestionKey.Scheduled).itemId }.question.correctOptionIndex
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

    @Test
    fun openingQueueWithoutDueItemsShowsNextDateWithoutStartingAReview() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val date = LocalDate(2026, 11, 27)
            val dueAt = date.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            val repository = FakeSpacedReviewRepository(emptyList(), dueAt)
            val queue = SpacedReviewQueueViewModel(repository)

            assertFalse(queue.state.value.isLoading)
            assertEquals(0, queue.state.value.dueCount)
            assertEquals(date, queue.state.value.nextDueDate)
            assertTrue(repository.submittedItemIds.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun topicSearchIgnoresCaseAndAccentAndRestoresTheQuery() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val catalog = PilotCatalog.content
            val sessions = catalog.topics.map { topic ->
                TopicReviewSession(topic, catalog.reviewQuestions.filter { it.topicId == topic.id })
            }
            val repository = FakeSpacedReviewRepository(emptyList(), topicSessions = sessions)
            val savedState = SavedStateHandle()
            val viewModel = ReviewTopicsViewModel(repository, savedState)

            for (term in listOf("  ACENTUACAO  ", "acentuação")) {
                viewModel.onAction(ReviewTopicsAction.QueryChanged(term))
                assertEquals(listOf("acentuacao"), viewModel.state.value.matchingTopics.map { it.id })
            }
            val restored = ReviewTopicsViewModel(repository, savedState)
            assertEquals(listOf("acentuacao"), restored.state.value.matchingTopics.map { it.id })

            restored.onAction(ReviewTopicsAction.QueryChanged("xyz😀"))
            assertTrue(restored.state.value.matchingTopics.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun topicCatalogRestoresTheOpenCategoryAndSearchCanFindNewTopics() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val topics = listOf(
                GrammarTopic("acentuacao", "Acentuação"),
                GrammarTopic("crase", "Crase"),
                GrammarTopic("novo-topico", "Assunto novo"),
            )
            val repository = FakeSpacedReviewRepository(
                dueItems = emptyList(),
                topicSessions = topics.map { TopicReviewSession(it, emptyList()) },
            )
            val savedState = SavedStateHandle()
            val viewModel = ReviewTopicsViewModel(repository, savedState)
            assertEquals(ReviewCategory.OTHER, viewModel.state.value.topics.single { it.id == "novo-topico" }.category)

            viewModel.onAction(ReviewTopicsAction.ToggleCategory(ReviewCategory.SPELLING))
            viewModel.onAction(ReviewTopicsAction.ToggleCategory(ReviewCategory.AGREEMENT_AND_GOVERNMENT))
            viewModel.onAction(ReviewTopicsAction.QueryChanged("novo"))

            val restored = ReviewTopicsViewModel(repository, savedState)
            assertEquals(ReviewCategory.AGREEMENT_AND_GOVERNMENT, restored.state.value.expandedCategory)
            assertEquals(listOf("novo-topico"), restored.state.value.matchingTopics.map { it.id })

            restored.onAction(ReviewTopicsAction.QueryChanged(""))
            assertEquals(ReviewCategory.AGREEMENT_AND_GOVERNMENT, restored.state.value.expandedCategory)
            restored.onAction(ReviewTopicsAction.ToggleCategory(ReviewCategory.AGREEMENT_AND_GOVERNMENT))
            assertEquals(null, ReviewTopicsViewModel(repository, savedState).state.value.expandedCategory)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun topicSessionFinishesWithoutDueItemsAndCountsEachConfirmationOnce() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val topic = PilotCatalog.content.topics.first { it.id == "crase" }
            val source = PilotCatalog.content.reviewQuestions.first { it.topicId == topic.id }
            val questions = listOf(source, source.copy(id = "second"))
            val repository = FakeSpacedReviewRepository(
                emptyList(),
                topicSessions = listOf(TopicReviewSession(topic, questions)),
            )
            val viewModel = SpacedReviewSessionViewModel(repository, topicId = topic.id)
            assertEquals(topic.name, viewModel.state.value.topicName)
            val wrong = (source.correctOptionIndex + 1) % source.options.size
            for (index in listOf(wrong, source.correctOptionIndex)) {
                viewModel.onAction(SpacedReviewSessionAction.SelectOption(index))
                viewModel.onAction(SpacedReviewSessionAction.ConfirmAnswer)
                viewModel.onAction(SpacedReviewSessionAction.ConfirmAnswer)
                assertEquals(source.explanation, viewModel.state.value.feedback?.explanation)
                viewModel.onAction(SpacedReviewSessionAction.Continue)
            }

            assertTrue(viewModel.state.value.isComplete)
            assertEquals(1, viewModel.state.value.correctCount)
            assertEquals(questions.map { it.id }, repository.submittedTopicQuestionIds)
            assertTrue(repository.submittedItemIds.isEmpty())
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
