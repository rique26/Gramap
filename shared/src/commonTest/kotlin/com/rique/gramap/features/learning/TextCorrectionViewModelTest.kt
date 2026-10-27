package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.GrammarCorrection
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRequestIdFactory
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionAction
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionViewModel
import kotlinx.coroutines.CompletableDeferred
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

/** Vetores: consentimento, emoji/500/501, falha e retry idempotente, resposta vazia, cota zero e duplo toque pendente. */
@OptIn(ExperimentalCoroutinesApi::class)
class TextCorrectionViewModelTest {
    @Test
    fun sendRequiresDisclosureAndInputChangesResetTheAcknowledgement() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeTextCorrectionRepository()
            val viewModel = viewModel(repository)
            val atLimit = "a".repeat(499) + "😀"

            viewModel.onAction(TextCorrectionAction.InputChanged(atLimit))
            assertEquals(500, viewModel.state.value.inputCharacterCount)
            assertFalse(viewModel.state.value.canSubmit)

            viewModel.onAction(TextCorrectionAction.DisclosureToggled)
            assertTrue(viewModel.state.value.canSubmit)
            viewModel.onAction(TextCorrectionAction.InputChanged(atLimit + "a"))
            assertEquals(501, viewModel.state.value.inputCharacterCount)
            assertFalse(viewModel.state.value.disclosureAccepted)
            assertFalse(viewModel.state.value.canSubmit)
            assertNull(viewModel.state.value.outcome)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun networkFailureKeepsTextAndRetryReusesTheSameIdempotencyKey() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val response = TextCorrectionOutcome(emptyList(), TextCorrectionQuota(9, Long.MAX_VALUE))
            val repository = FakeTextCorrectionRepository(
                responses = mutableListOf(
                    Result.Failure(TextCorrectionError.NETWORK),
                    Result.Success(response),
                ),
            )
            val viewModel = viewModel(repository)
            viewModel.onAction(TextCorrectionAction.InputChanged("texto para tentar novamente"))
            viewModel.onAction(TextCorrectionAction.DisclosureToggled)
            viewModel.onAction(TextCorrectionAction.Submit)

            assertEquals("texto para tentar novamente", viewModel.state.value.inputText)
            assertEquals(TextCorrectionError.NETWORK, viewModel.state.value.error)
            viewModel.onAction(TextCorrectionAction.Retry)

            assertEquals(2, repository.requests.size)
            assertEquals(repository.requests[0].second, repository.requests[1].second)
            assertEquals("texto para tentar novamente", repository.requests[0].first)
            assertEquals("texto para tentar novamente", repository.requests[1].first)
            assertEquals("", viewModel.state.value.inputText)
            assertTrue(viewModel.state.value.outcome?.corrections?.isEmpty() == true)
            assertEquals(9, viewModel.state.value.quota?.remainingToday)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun quotaExhaustionBlocksSubmissionBeforeCallingTheRepository() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeTextCorrectionRepository(
                quotaResult = Result.Success(TextCorrectionQuota(0, Long.MAX_VALUE)),
            )
            val viewModel = viewModel(repository)
            viewModel.onAction(TextCorrectionAction.InputChanged("texto"))
            viewModel.onAction(TextCorrectionAction.DisclosureToggled)
            assertFalse(viewModel.state.value.canSubmit)

            viewModel.onAction(TextCorrectionAction.Submit)

            assertEquals(TextCorrectionError.DAILY_QUOTA_EXHAUSTED, viewModel.state.value.error)
            assertTrue(repository.requests.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun duplicateSubmitWhileRequestIsPendingDoesNotStartASecondCall() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val response = TextCorrectionOutcome(emptyList(), TextCorrectionQuota(9, Long.MAX_VALUE))
            val repository = FakeTextCorrectionRepository().apply {
                pendingResponse = CompletableDeferred()
            }
            val viewModel = viewModel(repository)
            viewModel.onAction(TextCorrectionAction.InputChanged("texto"))
            viewModel.onAction(TextCorrectionAction.DisclosureToggled)
            viewModel.onAction(TextCorrectionAction.Submit)
            viewModel.onAction(TextCorrectionAction.Submit)

            assertTrue(viewModel.state.value.isSubmitting)
            assertEquals(1, repository.requests.size)
            repository.pendingResponse?.complete(Result.Success(response))
            assertFalse(viewModel.state.value.isSubmitting)
            assertEquals(9, viewModel.state.value.quota?.remainingToday)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun noProfileQuotaFailurePreventsSendingAndCanBeRetried() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeTextCorrectionRepository(
                quotaResult = Result.Failure(TextCorrectionError.PROFILE_NOT_STARTED),
            )
            val viewModel = viewModel(repository)

            assertFalse(viewModel.state.value.canSubmit)
            assertEquals(TextCorrectionError.PROFILE_NOT_STARTED, viewModel.state.value.error)
            assertTrue(repository.requests.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun correctionResultUsesCatalogTopicNameAndClearsTheSourceText() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val response = TextCorrectionOutcome(
                corrections = listOf(
                    GrammarCorrection("a professora", "à professora", "crase", "Há crase antes do artigo."),
                ),
                quota = TextCorrectionQuota(9, Long.MAX_VALUE),
            )
            val viewModel = viewModel(
                FakeTextCorrectionRepository(responses = mutableListOf(Result.Success(response))),
            )
            viewModel.onAction(TextCorrectionAction.InputChanged("Enviei a professora"))
            viewModel.onAction(TextCorrectionAction.DisclosureToggled)
            viewModel.onAction(TextCorrectionAction.Submit)

            assertEquals("", viewModel.state.value.inputText)
            assertEquals("Crase", viewModel.state.value.outcome?.corrections?.single()?.topicName)
            assertEquals("à professora", viewModel.state.value.outcome?.corrections?.single()?.corrected)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun viewModel(repository: FakeTextCorrectionRepository): TextCorrectionViewModel {
        var id = 0
        return TextCorrectionViewModel(
            repository = repository,
            requestIdFactory = TextCorrectionRequestIdFactory { "attempt-${++id}" },
            topics = PilotCatalog.content.topics,
        )
    }
}
