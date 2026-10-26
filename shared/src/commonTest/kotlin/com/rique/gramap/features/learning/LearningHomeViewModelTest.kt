package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Break vectors: anonymous start, whitespace/emoji name, blocked phase and interrupted progress priority. */
@OptIn(ExperimentalCoroutinesApi::class)
class LearningHomeViewModelTest {
    @Test
    fun profileStartsWithoutCredentialsAndKeepsUnicodeDisplayName() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeLearningRepository()
            val viewModel = LearningHomeViewModel(repository)
            assertFalse(viewModel.state.value.isProfileStarted)

            viewModel.onAction(LearningHomeAction.DisplayNameChanged("  👨‍👩‍👧‍👦 Ana  "))
            viewModel.onAction(LearningHomeAction.StartProfile)

            assertTrue(viewModel.state.value.isProfileStarted)
            assertEquals("👨‍👩‍👧‍👦 Ana", viewModel.state.value.displayName)
            assertEquals(1, viewModel.state.value.level)
            assertEquals(3, viewModel.state.value.stages.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun blankOptionalNameIsAcceptedAndLockedPhaseExplainsItsPrerequisite() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeLearningRepository()
            val viewModel = LearningHomeViewModel(repository)
            viewModel.onAction(LearningHomeAction.DisplayNameChanged(" \n\t "))
            viewModel.onAction(LearningHomeAction.StartProfile)
            assertEquals(null, viewModel.state.value.displayName)

            val locked = viewModel.state.value.stages.last()
            assertEquals(LessonAvailability.LOCKED, locked.availability)
            viewModel.onAction(LearningHomeAction.SelectLockedLesson(locked.id))
            assertTrue(viewModel.state.value.blockedMessage.orEmpty().contains(PilotCatalog.content.lessons[1].title))
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun continueTargetsTheSavedAttemptBeforeTheNextAvailablePhase() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = FakeLearningRepository()
            repository.startProfile(null)
            val activeLessonId = PilotCatalog.content.lessons.first().id
            repository.openLesson(activeLessonId)

            val viewModel = LearningHomeViewModel(repository)

            assertEquals(activeLessonId, viewModel.state.value.continueLessonId)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
