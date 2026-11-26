package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.model.LessonStageUi
import com.rique.gramap.features.learning.presentation.model.PhaseUi
import com.rique.gramap.features.learning.presentation.screens.LearningMapScreen
import com.rique.gramap.features.learning.presentation.viewmodel.LearningMapAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningMapState
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI regression vectors: SVG rendering on Android, selected-stage continuation, and blocked-stage behavior. */
class LearningMapScreenTest {
    private val lessons = PilotCatalog.content.lessons
    private val lessonStages = lessons.mapIndexed { index, lesson ->
        LessonStageUi(
            id = lesson.id,
            title = lesson.title,
            theme = lesson.theme,
            availability = when (index) {
                0 -> LessonAvailability.COMPLETED
                1 -> LessonAvailability.CURRENT
                else -> LessonAvailability.LOCKED
            },
            correctAnswers = if (index == 0) 4 else 0,
            answeredQuestions = if (index == 0) lesson.questions.size else 2,
            totalQuestions = lesson.questions.size,
        )
    }

    private val stages = lessonStages.map { lesson ->
        PhaseUi(lesson.id, lesson.title, listOf(lesson), lesson.availability, null)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mapRendersSvgBackedIslandsAndContinuesTheActiveStage() = runComposeUiTest {
        var continuedLessonId: String? = null
        val initialState = LearningMapState(
            isLoading = false,
            stages = stages,
            worldTitle = "O Alicerce",
            isPilot = true,
            selectedStageId = lessons[1].id,
        )
        setContent {
            val screenState = remember { mutableStateOf(initialState) }
            MaterialTheme {
                LearningMapScreen(
                    state = screenState.value,
                    onAction = { action ->
                        if (action is LearningMapAction.SelectStage) {
                            screenState.value = screenState.value.copy(selectedStageId = action.stageId)
                        }
                    },
                    onBack = {},
                    onContinue = { continuedLessonId = it },
                )
            }
        }

        onNodeWithText("O Alicerce").assertIsDisplayed()
        onNodeWithText("Fase atual").assertIsDisplayed()
        onNodeWithText("2 de ${lessons[1].questions.size} questões respondidas · 0 acertos").assertIsDisplayed()
        onNodeWithText("Continuar").performClick()
        assertEquals(lessons[1].id, continuedLessonId)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun selectingBlockedStageExplainsPrerequisiteAndDoesNotOfferContinue() = runComposeUiTest {
        val initialState = LearningMapState(
            isLoading = false,
            stages = stages,
            worldTitle = "O Alicerce",
            isPilot = true,
            selectedStageId = lessons[1].id,
        )
        setContent {
            val screenState = remember { mutableStateOf(initialState) }
            MaterialTheme {
                LearningMapScreen(
                    state = screenState.value,
                    onAction = { action ->
                        if (action is LearningMapAction.SelectStage) {
                            screenState.value = screenState.value.copy(selectedStageId = action.stageId)
                        }
                    },
                    onBack = {},
                    onContinue = {},
                )
            }
        }

        val blockedDescription = "Fase 3, ${lessons[2].title}, Bloqueada. ${lessonStages[2].answeredQuestions} de ${lessonStages[2].totalQuestions} exercícios respondidos."
        onNode(hasScrollAction() and hasAnyDescendant(hasContentDescription(blockedDescription)))
            .performScrollToNode(hasContentDescription(blockedDescription))
        onNodeWithContentDescription(blockedDescription).performClick()
        onNodeWithText("Fase bloqueada").assertIsDisplayed()
        onNodeWithText("Conclua a fase anterior para liberar esta lição.").assertIsDisplayed()
        onAllNodesWithText("Continuar").assertCountEquals(0)
    }
}
