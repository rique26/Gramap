package com.rique.gramap.features.learning.domain.model

import com.rique.gramap.core.domain.Error

data class GrammarCorrection(
    val original: String,
    val corrected: String,
    val topicId: String,
    val explanation: String,
)

data class TextCorrectionQuota(
    val remainingToday: Int,
    val resetsAtEpochMillis: Long,
) {
    val isExhausted: Boolean get() = remainingToday <= 0
}

data class TextCorrectionOutcome(
    val corrections: List<GrammarCorrection>,
    val quota: TextCorrectionQuota,
)

enum class TextCorrectionError : Error {
    PROFILE_NOT_STARTED,
    EMPTY_TEXT,
    TEXT_TOO_LONG,
    DAILY_QUOTA_EXHAUSTED,
    SERVICE_NOT_CONFIGURED,
    AUTHENTICATION_FAILED,
    NETWORK,
    TIMEOUT,
    SERVICE_UNAVAILABLE,
    INVALID_RESPONSE,
    STORAGE_FAILURE,
}

object TextCorrectionPolicy {
    const val MAX_TEXT_CODE_POINTS = 500
    const val MAX_CORRECTIONS_PER_RESPONSE = 50
    const val DAILY_LIMIT = 10

    fun characterCount(text: String): Int {
        var count = 0
        var index = 0
        while (index < text.length) {
            val current = text[index]
            if (current.isHighSurrogate() && index + 1 < text.length && text[index + 1].isLowSurrogate()) {
                index++
            }
            count++
            index++
        }
        return count
    }

    fun validateInput(text: String): TextCorrectionError? = when {
        text.isBlank() -> TextCorrectionError.EMPTY_TEXT
        characterCount(text) > MAX_TEXT_CODE_POINTS -> TextCorrectionError.TEXT_TOO_LONG
        else -> null
    }

    fun isValidResponse(
        inputText: String,
        corrections: List<GrammarCorrection>,
        remainingToday: Int,
        resetsAtEpochMillis: Long,
        knownTopicIds: Set<String>,
        nowEpochMillis: Long,
    ): Boolean =
        corrections.size <= MAX_CORRECTIONS_PER_RESPONSE &&
            remainingToday in 0 until DAILY_LIMIT &&
            resetsAtEpochMillis > nowEpochMillis &&
            corrections.all { correction ->
                correction.original.isNotBlank() &&
                    inputText.contains(correction.original) &&
                    correction.corrected.isNotBlank() &&
                    characterCount(correction.corrected) <= MAX_TEXT_CODE_POINTS &&
                    correction.topicId in knownTopicIds &&
                    correction.explanation.isNotBlank() &&
                    characterCount(correction.explanation) <= MAX_TEXT_CODE_POINTS
            }
}
