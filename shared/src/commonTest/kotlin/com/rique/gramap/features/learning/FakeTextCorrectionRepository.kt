package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRepository

class FakeTextCorrectionRepository(
    var quotaResult: Result<TextCorrectionQuota, TextCorrectionError> =
        Result.Success(TextCorrectionQuota(remainingToday = 10, resetsAtEpochMillis = Long.MAX_VALUE)),
    var responses: MutableList<Result<TextCorrectionOutcome, TextCorrectionError>> = mutableListOf(),
) : TextCorrectionRepository {
    val requests = mutableListOf<Pair<String, String>>()
    var pendingResponse: kotlinx.coroutines.CompletableDeferred<Result<TextCorrectionOutcome, TextCorrectionError>>? = null

    override suspend fun getDailyQuota(): Result<TextCorrectionQuota, TextCorrectionError> = quotaResult

    override suspend fun correct(
        text: String,
        requestId: String,
    ): Result<TextCorrectionOutcome, TextCorrectionError> {
        requests += text to requestId
        return pendingResponse?.await() ?: responses.removeAt(0)
    }
}
