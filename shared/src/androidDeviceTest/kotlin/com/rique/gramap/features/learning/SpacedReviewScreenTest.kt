package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.presentation.screens.SpacedReviewQueueScreen
import com.rique.gramap.features.learning.presentation.screens.SpacedReviewSessionScreen
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewQuestionKey
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewSessionItemUi
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewFeedbackUi
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewItemUi
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueState
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionState
import kotlin.test.Test
import kotlin.test.assertTrue

/** Estados visuais exigidos: fila vazia/vencida, respostas certa/errada e conclusão da sessão. */
class SpacedReviewScreenTest {
    private val question = PilotCatalog.content.reviewQuestions.first()
    private val item = SpacedReviewItemUi(
        id = 1L,
        topicName = PilotCatalog.content.topics.first { it.id == question.topicId }.name,
        prompt = question.prompt,
        options = question.options,
        dueAtEpochMillis = 1L,
    )

    private val sessionItem = ReviewSessionItemUi(
        key = ReviewQuestionKey.Scheduled(item.id),
        topicName = item.topicName,
        prompt = item.prompt,
        options = item.options,
    )

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun emptyQueueExplainsThatThereIsNothingToReview() = runComposeUiTest {
        setContent {
            MaterialTheme {
                SpacedReviewQueueScreen(
                    state = SpacedReviewQueueState(isLoading = false),
                    onAction = {},
                    onBack = {},
                    onStartSession = {},
                )
            }
        }

        onNodeWithText("Você está em dia. Não há itens para revisar.").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun dueQueueShowsFixedQuestionAndStartsASeparateSession() = runComposeUiTest {
        var started = false
        setContent {
            MaterialTheme {
                SpacedReviewQueueScreen(
                    state = SpacedReviewQueueState(isLoading = false, items = listOf(item)),
                    onAction = {},
                    onBack = {},
                    onStartSession = { started = true },
                )
            }
        }

        onNodeWithText("Itens vencidos: 1").assertIsDisplayed()
        onNodeWithText(item.prompt).assertIsDisplayed()
        onNodeWithText("Iniciar sessão de revisão").performClick()
        assertTrue(started)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun correctAndIncorrectAnswersShowFeedbackAndLockTheOptions() = runComposeUiTest {
        val wrongIndex = (question.correctOptionIndex + 1) % question.options.size
        setContent {
            MaterialTheme {
                SpacedReviewSessionScreen(
                    state = SpacedReviewSessionState(
                        isLoading = false,
                        items = listOf(sessionItem),
                        selectedOptionIndex = wrongIndex,
                        feedback = SpacedReviewFeedbackUi(
                            isCorrect = false,
                            correctOptionIndex = question.correctOptionIndex,
                            explanation = question.explanation,
                        ),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Vamos revisar este tópico").assertIsDisplayed()
        onNodeWithText("Resposta correta: ${question.options[question.correctOptionIndex]}").assertIsDisplayed()
        onNodeWithText(question.explanation).assertIsDisplayed()
        onNodeWithContentDescription("Alternativa ${wrongIndex + 1}: ${question.options[wrongIndex]}")
            .assertIsNotEnabled()
        onNodeWithText("Concluir sessão").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun correctFeedbackAndExplanationAreVisible() = runComposeUiTest {
        setContent {
            MaterialTheme {
                SpacedReviewSessionScreen(
                    state = SpacedReviewSessionState(
                        isLoading = false,
                        items = listOf(sessionItem),
                        selectedOptionIndex = question.correctOptionIndex,
                        feedback = SpacedReviewFeedbackUi(
                            isCorrect = true,
                            correctOptionIndex = question.correctOptionIndex,
                            explanation = question.explanation,
                        ),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Resposta correta").assertIsDisplayed()
        onNodeWithText(question.explanation).assertIsDisplayed()

    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun completedSessionShowsTheNumberOfReviewedItems() = runComposeUiTest {
        setContent {
            MaterialTheme {
                SpacedReviewSessionScreen(
                    state = SpacedReviewSessionState(
                        isLoading = false,
                        items = listOf(sessionItem),
                        isComplete = true,
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Sessão concluída. Itens revisados: 1.").assertIsDisplayed()
    }
}
