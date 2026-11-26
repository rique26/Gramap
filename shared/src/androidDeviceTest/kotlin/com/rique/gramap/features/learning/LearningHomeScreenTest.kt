package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.FOUNDATION_WORLD_ID
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.model.WorldProgressUi
import com.rique.gramap.features.learning.presentation.screens.LearningHomeScreen
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeState
import com.rique.gramap.features.learning.presentation.model.LessonStageUi
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI break vectors: map entry point, profile data, and stale future-pilot content on the Home screen. */
class LearningHomeScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tappingTheWorldCardOpensItsMap() = runComposeUiTest {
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
                    answeredQuestions = if (index == 0) lesson.questions.size else 0,
                    totalQuestions = lesson.questions.size,
                )
            },
            continueLessonId = lessons[1].id,
            worlds = listOf(
                WorldProgressUi(FOUNDATION_WORLD_ID, "O Alicerce", "Ortografia", 1, 9, isPilot = false),
                WorldProgressUi("o-imperio-das-palavras", "O Império das Palavras", "Classes de palavras", 0, 10, isPilot = false),
            ),
        )

        val openedMaps = mutableListOf<String>()
        setContent {
            MaterialTheme {
                LearningHomeScreen(
                    state = state,
                    onAction = {},
                    onOpenLesson = {},
                    onOpenReview = {},
                    onOpenTextCorrection = {},
                    onOpenMap = { openedMaps.add(it) },
                )
            }
        }

        onNodeWithText("Olá, Marta").assertIsDisplayed()
        onNodeWithText("Nível 2").assertIsDisplayed()
        onNodeWithText("110 XP").assertIsDisplayed()
        val scroll = onNode(hasScrollAction())
        for (title in state.worlds.map { it.title }) {
            scroll.performScrollToNode(hasText(title))
            onNodeWithText(title).assertIsDisplayed().performClick()
        }
        runOnIdle { assertEquals(state.worlds.map { it.id }, openedMaps) }
        onAllNodesWithText("Abrir mapa de fases").assertCountEquals(0)
        onAllNodesWithText("Bloqueada").assertCountEquals(0)
        lessons.forEach { lesson -> onAllNodesWithText(lesson.title).assertCountEquals(0) }
        onAllNodesWithText("Bloco 1").assertCountEquals(0)
        onAllNodesWithText("Ir para a fase atual").assertCountEquals(0)
        onAllNodesWithText("Mundo 5").assertCountEquals(0)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun homeContinueShortcutOpensTheSavedLesson() = runComposeUiTest {
        val lessons = PilotCatalog.content.lessons
        var openedLessonId: String? = null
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
                    answeredQuestions = 0,
                    totalQuestions = lesson.questions.size,
                )
            },
            continueLessonId = lessons.first().id,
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

        onNode(hasScrollAction()).performScrollToNode(hasText("Continuar"))
        onNodeWithText("Continuar").performClick()
        assertEquals(lessons.first().id, openedLessonId)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun legacyContinueCallbackStillTargetsTheCurrentLessonWhenNoMapCallbackIsPassed() = runComposeUiTest {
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
