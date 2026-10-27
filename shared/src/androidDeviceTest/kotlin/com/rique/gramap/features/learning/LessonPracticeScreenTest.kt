package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.presentation.screens.LessonPracticeScreen
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeState
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI break vectors: hidden feedback before confirmation, immutable answered options, and replay result rendering. */
class LessonPracticeScreenTest {
    private val lesson = PilotCatalog.content.lessons.first()
    private val question = lesson.questions.first() as CatalogQuestion
    private val session = LessonSession(
        lesson = lesson,
        topicNames = PilotCatalog.content.topics.associate { it.id to it.name },
        attemptId = "attempt-ui",
        currentQuestionIndex = 0,
        confirmedAnswers = emptyList(),
    )

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun questionDoesNotRevealFeedbackUntilAnAnswerIsConfirmed() = runComposeUiTest {
        var action: LessonPracticeAction? = null
        val state = LessonPracticeState(lessonId = lesson.id, isLoading = false, session = session)
        setContent {
            MaterialTheme {
                LessonPracticeScreen(state = state, onAction = { action = it }, onBack = {})
            }
        }

        onNodeWithText("Questão 1 de ${lesson.questions.size}").assertIsDisplayed()
        onNodeWithText(question.prompt).assertIsDisplayed()
        onAllNodesWithText(question.explanation).assertCountEquals(0)
        onNodeWithText("Confirmar resposta").assertIsNotEnabled()
        onNodeWithContentDescription("Alternativa 1: ${question.options[0]}").performClick()
        assertEquals(LessonPracticeAction.SelectOption(0), action)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun wrongFeedbackShowsCorrectionAndLocksTheSelectedAnswer() = runComposeUiTest {
        val wrongIndex = (question.correctOptionIndex + 1) % question.options.size
        val feedback = LessonAnswerFeedback(
            questionId = question.id,
            answer = LessonAnswer.Choice(wrongIndex),
            isCorrect = false,
            correctAnswer = question.options[question.correctOptionIndex],
            explanation = question.explanation,
        )
        val state = LessonPracticeState(
            lessonId = lesson.id,
            isLoading = false,
            session = session,
            selectedAnswer = LessonAnswer.Choice(wrongIndex),
            feedback = feedback,
        )
        setContent {
            MaterialTheme {
                LessonPracticeScreen(state = state, onAction = {}, onBack = {})
            }
        }

        onNodeWithText("Vamos revisar este tópico").assertIsDisplayed()
        onNodeWithText("Resposta correta: ${question.options[question.correctOptionIndex]}").assertIsDisplayed()
        onNodeWithText(question.explanation).assertIsDisplayed()
        onNodeWithContentDescription("Alternativa ${wrongIndex + 1}: ${question.options[wrongIndex]}").assertIsNotEnabled()
        onNodeWithText("Próxima questão").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun correctFeedbackShowsTheExplanationAndKeepsOptionsLocked() = runComposeUiTest {
        val feedback = LessonAnswerFeedback(
            questionId = question.id,
            answer = LessonAnswer.Choice(question.correctOptionIndex),
            isCorrect = true,
            correctAnswer = question.options[question.correctOptionIndex],
            explanation = question.explanation,
        )
        val state = LessonPracticeState(
            lessonId = lesson.id,
            isLoading = false,
            session = session,
            selectedAnswer = LessonAnswer.Choice(question.correctOptionIndex),
            feedback = feedback,
        )
        setContent {
            MaterialTheme {
                LessonPracticeScreen(state = state, onAction = {}, onBack = {})
            }
        }

        onNodeWithText("Resposta correta").assertIsDisplayed()
        onNodeWithText(question.explanation).assertIsDisplayed()
        onNodeWithContentDescription("Alternativa ${question.correctOptionIndex + 1}: ${question.options[question.correctOptionIndex]}")
            .assertIsNotEnabled()
        onNodeWithText("Próxima questão").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun resultDisplaysScoreAndXpAwardedForThisAttempt() = runComposeUiTest {
        val result = LessonResult(
            lessonId = lesson.id,
            correctAnswers = 2,
            totalQuestions = 4,
            incorrectAnswers = 2,
            xpAwarded = 0,
            xpTotal = 40,
            errorsByTopic = emptyList(),
        )
        val state = LessonPracticeState(lessonId = lesson.id, isLoading = false, session = session, result = result)
        setContent {
            MaterialTheme {
                LessonPracticeScreen(state = state, onAction = {}, onBack = {})
            }
        }

        onNodeWithText("Resultado da lição").assertIsDisplayed()
        onNodeWithText("2 acertos de 4").assertIsDisplayed()
        onNodeWithText("XP desta lição: 0").assertIsDisplayed()
        onNodeWithText("XP total: 40").assertIsDisplayed()
    }
}
