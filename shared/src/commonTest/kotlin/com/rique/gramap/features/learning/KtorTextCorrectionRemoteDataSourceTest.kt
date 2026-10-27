package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.CorrectionServiceConfig
import com.rique.gramap.features.learning.data.KtorTextCorrectionRemoteDataSource
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Vetores: credencial ausente, rota errada, payload privado, token/chave repetidos, 401/429 e contrato adulterado. */
class KtorTextCorrectionRemoteDataSourceTest {
    @Test
    fun sendsTextOnlyToHttpsIntermediaryWithAnonymousBearerAndStableRetryKey() = runTest {
        var capturedRequest: HttpRequestData? = null
        val client = client(
            body = """{"corrections":[],"remainingToday":9,"resetsAtEpochMillis":${Long.MAX_VALUE}}""",
            onRequest = { capturedRequest = it },
        )
        try {
            val source = source(client)
            val result = source.correct("Sem erro 😀", "anon-profile-token", "attempt-key")

            assertIs<Result.Success<*>>(result)
            val request = requireNotNull(capturedRequest)
            assertEquals("/v1/text-corrections", request.url.encodedPath)
            assertEquals("Bearer anon-profile-token", request.headers[HttpHeaders.Authorization])
            assertEquals("attempt-key", request.headers["Idempotency-Key"])
            val body = request.body as TextContent
            assertTrue(body.text.contains("Sem erro 😀"))
            assertTrue(body.text.contains("clientLocalDate"))
            assertTrue(body.text.contains("timeZoneId"))
        } finally {
            client.close()
        }
    }

    @Test
    fun rejectsUnknownTopicsAndSnippetsThatWereNotInTheSubmittedText() = runTest {
        val bodies = listOf(
            """{"corrections":[{"original":"a professora","corrected":"à professora","topicId":"fora","explanation":"Explicação."}],"remainingToday":9,"resetsAtEpochMillis":${Long.MAX_VALUE}}""",
            """{"corrections":[{"original":"outro trecho","corrected":"à professora","topicId":"crase","explanation":"Explicação."}],"remainingToday":9,"resetsAtEpochMillis":${Long.MAX_VALUE}}""",
        )
        for (body in bodies) {
            val client = client(body)
            try {
                val result = source(client).correct("Enviei a mensagem a professora.", "anon-token", "key")
                assertEquals(Result.Failure(TextCorrectionError.INVALID_RESPONSE), result)
            } finally {
                client.close()
            }
        }
    }

    @Test
    fun malformedJsonAndRequestTimeoutAreRecoverableFailures() = runTest {
        val malformedClient = client("""{"remainingToday":9,"resetsAtEpochMillis":${Long.MAX_VALUE}}""")
        try {
            assertEquals(
                Result.Failure(TextCorrectionError.INVALID_RESPONSE),
                source(malformedClient).correct("Texto", "anon-token", "key"),
            )
        } finally {
            malformedClient.close()
        }

        val timeoutClient = HttpClient(
            MockEngine { request -> throw HttpRequestTimeoutException(request.url.toString(), 1L) },
        ) {
            install(ContentNegotiation) { json() }
            install(HttpTimeout)
        }
        try {
            assertEquals(
                Result.Failure(TextCorrectionError.TIMEOUT),
                source(timeoutClient).correct("Texto", "anon-token", "key"),
            )
        } finally {
            timeoutClient.close()
        }
    }

    @Test
    fun mapsQuotaAuthenticationAndServiceStatuses() = runTest {
        val statusCases = listOf(
            HttpStatusCode.Unauthorized to TextCorrectionError.AUTHENTICATION_FAILED,
            HttpStatusCode.TooManyRequests to TextCorrectionError.DAILY_QUOTA_EXHAUSTED,
            HttpStatusCode.ServiceUnavailable to TextCorrectionError.SERVICE_UNAVAILABLE,
        )
        for ((status, expectedError) in statusCases) {
            val client = client("{}", status)
            try {
                val result = source(client).correct("Texto", "anon-token", "key")
                assertEquals(Result.Failure(expectedError), result)
            } finally {
                client.close()
            }
        }

        val unconfigured = KtorTextCorrectionRemoteDataSource(
            httpClient = client("{}", onRequest = { error("Uma URL insegura não pode iniciar uma chamada") }),
            config = CorrectionServiceConfig("http://inseguro.example"),
            catalog = PilotCatalog.content,
            nowEpochMillis = { 1_000L },
        )
        val unsafeResult = unconfigured.correct("Texto", "anon-token", "key")
        assertEquals(Result.Failure(TextCorrectionError.SERVICE_NOT_CONFIGURED), unsafeResult)
    }

    private fun source(client: HttpClient) = KtorTextCorrectionRemoteDataSource(
        httpClient = client,
        config = CorrectionServiceConfig("https://correction.example"),
        catalog = PilotCatalog.content,
        nowEpochMillis = { 1_000L },
    )

    private fun client(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        onRequest: (HttpRequestData) -> Unit = {},
    ): HttpClient = HttpClient(
        MockEngine { request ->
            onRequest(request)
            respond(
                content = ByteReadChannel(body),
                status = status,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        },
    ) {
        install(ContentNegotiation) { json() }
        install(HttpTimeout)
    }
}
