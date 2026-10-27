package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.domain.model.GrammarCorrection
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionPolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Vetores: vazio/espaços, limite 499/500/501, emoji surrogate, ZWJ, tópico desconhecido, trecho falso e cota/expiração inválidas. */
class TextCorrectionPolicyTest {
    @Test
    fun inputCountsUnicodeCodePointsAndRejectsOnlyPastTheLimit() {
        assertEquals(1, TextCorrectionPolicy.characterCount("😀"))
        assertEquals(7, TextCorrectionPolicy.characterCount("👨‍👩‍👧‍👦"))
        assertEquals(null, TextCorrectionPolicy.validateInput("a".repeat(499)))
        assertEquals(null, TextCorrectionPolicy.validateInput("a".repeat(500)))
        assertEquals(TextCorrectionError.TEXT_TOO_LONG, TextCorrectionPolicy.validateInput("a".repeat(501)))
        assertEquals(TextCorrectionError.EMPTY_TEXT, TextCorrectionPolicy.validateInput(" \n\t "))
    }

    @Test
    fun validEmptyResultConsumesAResponseAndAllowsTheLastRemainingCount() {
        assertTrue(
            TextCorrectionPolicy.isValidResponse(
                inputText = "Sem erro.",
                corrections = emptyList(),
                remainingToday = 0,
                resetsAtEpochMillis = 2_000L,
                knownTopicIds = setOf("crase"),
                nowEpochMillis = 1_000L,
            ),
        )
    }

    @Test
    fun correctionMustMatchInputAndKnownTopicAndHaveShortExplanation() {
        val valid = GrammarCorrection(
            original = "a professora",
            corrected = "à professora",
            topicId = "crase",
            explanation = "Ocorre crase antes do artigo.",
        )
        assertTrue(validResponse(valid))
        assertFalse(validResponse(valid.copy(original = "a diretora")))
        assertFalse(validResponse(valid.copy(topicId = "tema-fora-do-piloto")))
        assertFalse(validResponse(valid.copy(explanation = " ")))
        assertFalse(validResponse(valid.copy(explanation = "x".repeat(501))))
    }

    @Test
    fun rejectsInvalidQuotaCountsAndExpiredResetTimes() {
        assertFalse(validResponse(remaining = -1))
        assertFalse(validResponse(remaining = TextCorrectionPolicy.DAILY_LIMIT))
        assertFalse(validResponse(resetAt = 1_000L))
    }

    @Test
    fun responseWithTooManyCorrectionItemsIsRejected() {
        val correction = GrammarCorrection("a professora", "à professora", "crase", "Explicação")
        assertFalse(
            TextCorrectionPolicy.isValidResponse(
                inputText = "a professora",
                corrections = List(TextCorrectionPolicy.MAX_CORRECTIONS_PER_RESPONSE + 1) { correction },
                remainingToday = 9,
                resetsAtEpochMillis = 2_000L,
                knownTopicIds = setOf("crase"),
                nowEpochMillis = 1_000L,
            ),
        )
    }

    private fun validResponse(
        correction: GrammarCorrection = GrammarCorrection("a professora", "à professora", "crase", "Explicação."),
        remaining: Int = 9,
        resetAt: Long = 2_000L,
    ) = TextCorrectionPolicy.isValidResponse(
        inputText = "Enviei a mensagem a professora.",
        corrections = listOf(correction),
        remainingToday = remaining,
        resetsAtEpochMillis = resetAt,
        knownTopicIds = setOf("crase"),
        nowEpochMillis = 1_000L,
    )
}
