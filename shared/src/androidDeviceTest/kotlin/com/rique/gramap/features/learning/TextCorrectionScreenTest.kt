package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.presentation.screens.TextCorrectionScreen
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionAction
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionOutcomeUi
import com.rique.gramap.features.learning.presentation.viewmodel.GrammarCorrectionUi
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionState
import kotlin.test.Test
import kotlin.test.assertEquals

/** UI break vectors: disclosure gate, 501 chars, loading, recoverable retry, empty result, corrections and exhausted quota. */
class TextCorrectionScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun entryShowsCounterAndRequiresDisclosureBeforeSending() = runComposeUiTest {
        var action: TextCorrectionAction? = null
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState(text = "Texto"),
                    onAction = { action = it },
                    onBack = {},
                )
            }
        }

        onNodeWithText("5 / 500 caracteres").assertIsDisplayed()
        onNodeWithText("Ao enviar, seu texto será transmitido ao serviço de correção. Ele não será salvo no aparelho.")
            .assertIsDisplayed()
        onNodeWithText("Enviar para correção").assertIsNotEnabled()
        onNodeWithText("Entendo que o texto será enviado para análise.").performClick()
        assertEquals(TextCorrectionAction.DisclosureToggled, action)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun overLimitTextShowsCounterAndPreventsSubmission() = runComposeUiTest {
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState(text = "a".repeat(501)),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("501 / 500 caracteres").assertIsDisplayed()
        onNodeWithText("O texto ultrapassa o limite de 500 caracteres.").assertIsDisplayed()
        onNodeWithText("Enviar para correção").assertIsNotEnabled()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun loadingStateKeepsTextVisibleAndExplainsTheRequest() = runComposeUiTest {
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState(text = "texto mantido", submitting = true, accepted = true),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Enviando texto para correção…").assertIsDisplayed()
        onNodeWithText("texto mantido").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun correctionResultShowsOriginalCorrectedTopicAndReviewQueueNotice() = runComposeUiTest {
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState().copy(
                        outcome = TextCorrectionOutcomeUi(
                            corrections = listOf(
                                GrammarCorrectionUi(
                                    original = "a professora",
                                    corrected = "à professora",
                                    topicName = "Crase",
                                    explanation = "O verbo pede a preposição a; antes do artigo a ocorre crase.",
                                ),
                            ),
                            quota = TextCorrectionQuota(remainingToday = 9, resetsAtEpochMillis = Long.MAX_VALUE),
                        ),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Resultado da correção").assertIsDisplayed()
        onNodeWithText("Trecho original: a professora").assertIsDisplayed()
        onNodeWithText("Forma correta: à professora").assertIsDisplayed()
        onNodeWithText("Tópico: Crase").assertIsDisplayed()
        onNodeWithText("1 erro entrou na sua fila de revisão.").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun emptyCorrectionListShowsPositiveMessageInsteadOfAnEmptyList() = runComposeUiTest {
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState().copy(
                        outcome = TextCorrectionOutcomeUi(
                            corrections = emptyList(),
                            quota = TextCorrectionQuota(remainingToday = 9, resetsAtEpochMillis = Long.MAX_VALUE),
                        ),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Seu texto já está correto. Continue assim!").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun recoverableFailureOffersRetryAndKeepsTheTextInTheScreenState() = runComposeUiTest {
        var action: TextCorrectionAction? = null
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState(text = "texto privado", accepted = true)
                        .copy(error = TextCorrectionError.NETWORK),
                    onAction = { action = it },
                    onBack = {},
                )
            }
        }

        onNodeWithText("texto privado").assertIsDisplayed()
        onNodeWithText("Não foi possível conectar. Seu texto continua nesta tela para uma nova tentativa.")
            .assertIsDisplayed()
        onNodeWithText("Tentar novamente").performClick()
        assertEquals(TextCorrectionAction.Retry, action)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun exhaustedQuotaExplainsRenewalAndDisablesSending() = runComposeUiTest {
        setContent {
            MaterialTheme {
                TextCorrectionScreen(
                    state = entryState(text = "texto", accepted = true)
                        .copy(quota = TextCorrectionQuota(remainingToday = 0, resetsAtEpochMillis = Long.MAX_VALUE)),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("Você usou as 10 correções de hoje. Tente novamente após a renovação da cota.")
            .assertIsDisplayed()
        onNodeWithText("A cota renova à meia-noite no horário local.").assertIsDisplayed()
        onNodeWithText("Enviar para correção").assertIsNotEnabled()
    }

    private fun entryState(
        text: String = "",
        submitting: Boolean = false,
        accepted: Boolean = false,
    ) = TextCorrectionState(
        inputText = text,
        disclosureAccepted = accepted,
        isLoadingQuota = false,
        isSubmitting = submitting,
        quota = TextCorrectionQuota(remainingToday = 10, resetsAtEpochMillis = Long.MAX_VALUE),
    )
}
