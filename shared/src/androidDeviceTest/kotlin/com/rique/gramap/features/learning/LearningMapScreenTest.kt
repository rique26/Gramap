package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.screens.LearningMapScreen
import com.rique.gramap.features.learning.presentation.viewmodel.LessonStageUi
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI regression vectors: SVG rendering on Android, selected-stage continuation, and blocked-stage behavior. */
class LearningMapScreenTest {
    private val lessons = PilotCatalog.content.lessons
    private val stages = lessons.mapIndexed { index, lesson ->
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

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mapRendersSvgBackedIslandsAndContinuesTheActiveStage() = runComposeUiTest {
        var continuedLessonId: String? = null
        setContent {
            MaterialTheme {
                LearningMapScreen(
                    stages = stages,
                    continueLessonId = lessons[1].id,
                    isLoading = false,
                    onBack = {},
                    onContinue = { continuedLessonId = it },
                )
            }
        }

        onNodeWithText("O Alicerce").assertIsDisplayed()
        onNodeWithText("Fase atual").assertIsDisplayed()
        onNodeWithText("2 de ${lessons[1].questions.size} exercícios respondidos · 0 acertos").assertIsDisplayed()
        onNodeWithText("Continuar").performClick()
        assertEquals(lessons[1].id, continuedLessonId)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun selectingBlockedStageExplainsPrerequisiteAndDoesNotOfferContinue() = runComposeUiTest {
        setContent {
            MaterialTheme {
                LearningMapScreen(
                    stages = stages,
                    continueLessonId = lessons[1].id,
                    isLoading = false,
                    onBack = {},
                    onContinue = {},
                )
            }
        }

        val blockedDescription = "Fase 3, ${lessons[2].title}, Bloqueada, ${stages[2].answeredQuestions} de ${stages[2].totalQuestions} exercícios respondidos"
        onNode(hasScrollAction()).performScrollToNode(hasContentDescription(blockedDescription))
        onNodeWithContentDescription(blockedDescription).performClick()
        onNodeWithText("Fase bloqueada").assertIsDisplayed()
        onNodeWithText("Conclua a fase anterior para liberar esta lição.").assertIsDisplayed()
        onAllNodesWithText("Continuar").assertCountEquals(0)
    }
}
