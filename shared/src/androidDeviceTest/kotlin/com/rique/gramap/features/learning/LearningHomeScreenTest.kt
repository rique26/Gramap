package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.screens.LearningHomeScreen
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeState
import com.rique.gramap.features.learning.presentation.viewmodel.LessonStageUi
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI break vectors: completed/current/locked labels, locked taps, and stale map/future-pilot content. */
class LearningHomeScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun homeListsOnlyPilotPhasesAndShowsTheirProgressStates() = runComposeUiTest {
        val lessons = PilotCatalog.content.lessons
        val state = LearningHomeState(
            isLoading = false,
            isProfileStarted = true,
            displayName = "Marta",
            displayNameDraft = "Marta",
            level = 2,
            xpTotal = 110,
            stages = lessons.mapIndexed { index, lesson ->
                LessonStageUi(
                    id = lesson.id,
                    title = lesson.title,
                    theme = lesson.theme,
                    availability = when (index) {
                        0 -> LessonAvailability.COMPLETED
                        1 -> LessonAvailability.CURRENT
                        else -> LessonAvailability.LOCKED
                    },
                    correctAnswers = if (index == 0) 3 else 0,
                    totalQuestions = lesson.questions.size,
                )
            },
            continueLessonId = lessons[1].id,
        )

        setContent {
            MaterialTheme {
                LearningHomeScreen(
                    state = state,
                    onAction = {},
                    onOpenLesson = {},
                    onOpenReview = {},
                    onOpenTextCorrection = {},
                )
            }
        }

        onNodeWithText("Olá, Marta").assertIsDisplayed()
        onNodeWithText("Nível 2").assertIsDisplayed()
        onNodeWithText("110 XP").assertIsDisplayed()
        onNodeWithText("Concluída").assertIsDisplayed()
        onNodeWithText("Atual").assertIsDisplayed()
        val lessonList = onNode(hasScrollAction())
        lessonList.performScrollToNode(hasText("Bloqueada"))
        onNodeWithText("Bloqueada").assertIsDisplayed()
        lessons.forEach { lesson ->
            lessonList.performScrollToNode(hasText(lesson.title))
            onNodeWithText(lesson.title).assertIsDisplayed()
        }
        onAllNodesWithText("Bloco 1").assertCountEquals(0)
        onAllNodesWithText("Ir para a fase atual").assertCountEquals(0)
        onAllNodesWithText("Mundo 5").assertCountEquals(0)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tappingLockedPhaseDispatchesItsPrerequisiteAction() = runComposeUiTest {
        val lessons = PilotCatalog.content.lessons
        var selectedAction: LearningHomeAction? = null
        val state = LearningHomeState(
            isLoading = false,
            isProfileStarted = true,
            stages = lessons.mapIndexed { index, lesson ->
                LessonStageUi(
                    id = lesson.id,
                    title = lesson.title,
                    theme = lesson.theme,
                    availability = if (index == 0) LessonAvailability.CURRENT else LessonAvailability.LOCKED,
                    correctAnswers = 0,
                    totalQuestions = lesson.questions.size,
                )
            },
            continueLessonId = lessons.first().id,
        )

        setContent {
            MaterialTheme {
                LearningHomeScreen(
                    state = state,
                    onAction = { selectedAction = it },
                    onOpenLesson = {},
                    onOpenReview = {},
                    onOpenTextCorrection = {},
                )
            }
        }

        val lockedLesson = hasContentDescription("${lessons.last().title}, Bloqueada")
        onNode(hasScrollAction()).performScrollToNode(lockedLesson)
        onNodeWithContentDescription("${lessons.last().title}, Bloqueada").performClick()

        assertEquals(LearningHomeAction.SelectLockedLesson(lessons.last().id), selectedAction)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun continueButtonOpensTheLessonSelectedByProgression() = runComposeUiTest {
        val lessonId = PilotCatalog.content.lessons[1].id
        var openedLessonId: String? = null
        val state = LearningHomeState(
            isLoading = false,
            isProfileStarted = true,
            stages = emptyList(),
            continueLessonId = lessonId,
        )

        setContent {
            MaterialTheme {
                LearningHomeScreen(
                    state = state,
                    onAction = {},
                    onOpenLesson = { openedLessonId = it },
                    onOpenReview = {},
                    onOpenTextCorrection = {},
                )
            }
        }

        onNodeWithText("Continuar").performClick()

        assertEquals(lessonId, openedLessonId)
    }
}
