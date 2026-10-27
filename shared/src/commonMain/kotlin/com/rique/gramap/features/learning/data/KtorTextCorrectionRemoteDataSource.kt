package com.rique.gramap.features.learning.data

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.GrammarCorrection
import com.rique.gramap.features.learning.domain.model.LearningCatalog
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionPolicy
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRemoteDataSource
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.timeout
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlin.time.Clock

class KtorTextCorrectionRemoteDataSource(
    private val httpClient: HttpClient,
    private val config: CorrectionServiceConfig,
    catalog: LearningCatalog,
    private val nowEpochMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : TextCorrectionRemoteDataSource {
    private val knownTopicIds = catalog.topics.mapTo(mutableSetOf()) { it.id }

    override suspend fun correct(
        text: String,
        anonymousProfileToken: String,
        requestId: String,
    ): Result<TextCorrectionOutcome, TextCorrectionError> {
        if (config.baseUrl.isBlank() || !config.baseUrl.startsWith("https://", ignoreCase = true)) {
            return Result.Failure(TextCorrectionError.SERVICE_NOT_CONFIGURED)
        }
        if (anonymousProfileToken.isBlank() || requestId.isBlank()) {
            return Result.Failure(TextCorrectionError.AUTHENTICATION_FAILED)
        }

        return try {
            val response = httpClient.post("${config.baseUrl.trimEnd('/')}/v1/text-corrections") {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                headers.append(HttpHeaders.Authorization, "Bearer $anonymousProfileToken")
                headers.append(IDEMPOTENCY_HEADER, requestId)
                val timeZone = TimeZone.currentSystemDefault()
                val localDate = Instant.fromEpochMilliseconds(nowEpochMillis()).toLocalDateTime(timeZone).date
                setBody(CorrectionRequestDto(text, localDate.toString(), timeZone.id))
                timeout {
                    requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
                    connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
                    socketTimeoutMillis = REQUEST_TIMEOUT_MILLIS
                }
            }

            when {
                response.status.value == 401 || response.status.value == 403 ->
                    Result.Failure(TextCorrectionError.AUTHENTICATION_FAILED)
                response.status.value == 429 ->
                    Result.Failure(TextCorrectionError.DAILY_QUOTA_EXHAUSTED)
                response.status.value !in 200..299 ->
                    Result.Failure(TextCorrectionError.SERVICE_UNAVAILABLE)
                else -> {
                    val dto = try {
                        response.body<CorrectionResponseDto>()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        return Result.Failure(TextCorrectionError.INVALID_RESPONSE)
                    }
                    val corrections = dto.corrections.map { it.toDomain() }
                    val now = nowEpochMillis()
                    if (!TextCorrectionPolicy.isValidResponse(
                            inputText = text,
                            corrections = corrections,
                            remainingToday = dto.remainingToday,
                            resetsAtEpochMillis = dto.resetsAtEpochMillis,
                            knownTopicIds = knownTopicIds,
                            nowEpochMillis = now,
                        )
                    ) {
                        Result.Failure(TextCorrectionError.INVALID_RESPONSE)
                    } else {
                        Result.Success(
                            TextCorrectionOutcome(
                                corrections = corrections,
                                quota = TextCorrectionQuota(dto.remainingToday, dto.resetsAtEpochMillis),
                            ),
                        )
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: HttpRequestTimeoutException) {
            Result.Failure(TextCorrectionError.TIMEOUT)
        } catch (_: ConnectTimeoutException) {
            Result.Failure(TextCorrectionError.TIMEOUT)
        } catch (_: SocketTimeoutException) {
            Result.Failure(TextCorrectionError.TIMEOUT)
        } catch (_: SerializationException) {
            Result.Failure(TextCorrectionError.INVALID_RESPONSE)
        } catch (_: Exception) {
            Result.Failure(TextCorrectionError.NETWORK)
        }
    }

    private fun CorrectionDto.toDomain() = GrammarCorrection(
        original = original,
        corrected = corrected,
        topicId = topicId,
        explanation = explanation,
    )

    @Serializable
    private data class CorrectionRequestDto(
        val text: String,
        val clientLocalDate: String,
        val timeZoneId: String,
    )

    @Serializable
    private data class CorrectionResponseDto(
        val corrections: List<CorrectionDto>,
        val remainingToday: Int,
        val resetsAtEpochMillis: Long,
    )

    @Serializable
    private data class CorrectionDto(
        val original: String,
        val corrected: String,
        val topicId: String,
        val explanation: String,
    )

    private companion object {
        const val IDEMPOTENCY_HEADER = "Idempotency-Key"
        const val REQUEST_TIMEOUT_MILLIS = 20_000L
        const val CONNECT_TIMEOUT_MILLIS = 8_000L
    }
}
