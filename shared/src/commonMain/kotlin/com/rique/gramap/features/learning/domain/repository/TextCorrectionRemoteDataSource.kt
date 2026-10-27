package com.rique.gramap.features.learning.domain.repository

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome

interface TextCorrectionRemoteDataSource {
    suspend fun correct(
        text: String,
        anonymousProfileToken: String,
        requestId: String,
    ): Result<TextCorrectionOutcome, TextCorrectionError>
}
