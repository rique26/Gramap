package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Vetores: estado antes da resposta do repositório, catálogo sem progresso e falha seguida de nova tentativa. */
@OptIn(ExperimentalCoroutinesApi::class)
class LearningStatisticsViewModelTest {
    @Test
    fun startsLoadingThenShowsEmptyStatisticsForThePilot() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = LearningStatisticsViewModel(FakeLearningRepository())

            assertTrue(viewModel.state.value.isLoading)
            assertNull(viewModel.state.value.statistics)
            assertNull(viewModel.state.value.error)

            runCurrent()

            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertNull(state.error)
            assertEquals(0, state.statistics?.completedLessons)
            assertEquals(PilotCatalog.content.lessons.size, state.statistics?.totalLessons)
            assertEquals(0, state.statistics?.completionPercent)
            assertEquals(0L, state.statistics?.xpTotal)
            assertEquals(emptyList(), state.statistics?.topicsWithErrors)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun retryAfterRepositoryFailureReplacesTheErrorWithFreshStatistics() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeLearningRepository().apply {
                statisticsError = LearningError.STORAGE_FAILURE
            }
            val viewModel = LearningStatisticsViewModel(repository)
            runCurrent()

            assertFalse(viewModel.state.value.isLoading)
            assertEquals(LearningError.STORAGE_FAILURE, viewModel.state.value.error)
            assertNull(viewModel.state.value.statistics)

            repository.statisticsError = null
            viewModel.onAction(LearningStatisticsAction.RetryLoad)
            runCurrent()

            assertFalse(viewModel.state.value.isLoading)
            assertNull(viewModel.state.value.error)
            assertEquals(0, viewModel.state.value.statistics?.completedLessons)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
