package com.rique.gramap.features.learning.domain.repository

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota

interface TextCorrectionRepository {
    suspend fun getDailyQuota(): Result<TextCorrectionQuota, TextCorrectionError>

    suspend fun correct(text: String, requestId: String): Result<TextCorrectionOutcome, TextCorrectionError>
}

fun interface TextCorrectionRequestIdFactory {
    fun create(): String
}
