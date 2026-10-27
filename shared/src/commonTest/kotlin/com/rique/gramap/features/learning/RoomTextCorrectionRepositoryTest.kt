package com.rique.gramap.features.learning

import com.rique.gramap.core.data.local.database.dao.ProfileDao
import com.rique.gramap.core.data.local.database.dao.ValidQuotaUseDao
import com.rique.gramap.core.data.local.database.entity.ProfileEntity
import com.rique.gramap.core.data.local.database.entity.ValidQuotaUseEntity
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.EpochMillisClock
import com.rique.gramap.features.learning.data.RoomTextCorrectionRepository
import com.rique.gramap.features.learning.domain.model.GrammarCorrection
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionPolicy
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRemoteDataSource
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** Vetores: sem perfil, resposta vazia válida, múltiplos erros, falha de cada classe e limite 10 sem nova chamada. */
class RoomTextCorrectionRepositoryTest {
    @Test
    fun emptyValidResponseConsumesOneUseAndDoesNotCreateReviewErrors() = runTest {
        val harness = harness()
        val result = harness.repository.correct("Texto sem erros", "request-1")

        assertIs<Result.Success<*>>(result)
        assertEquals(1, harness.quotaDao.uses.size)
        assertEquals(emptyList(), harness.reviewRepository.recordedTextCorrectionTopics)
        assertEquals("perfil-anonimo", harness.remote.profileToken)
        assertEquals("request-1", harness.remote.requestId)
        assertEquals(9, (result as Result.Success).data.quota.remainingToday)
    }

    @Test
    fun validCorrectionsRecordTopicsWithoutPassingOrSavingTheTextInReview() = runTest {
        val harness = harness(
            response = TextCorrectionOutcome(
                corrections = listOf(
                    GrammarCorrection("a professora", "à professora", "crase", "Explicação"),
                    GrammarCorrection("os aluno", "os alunos", "concordancia-verbal", "Explicação"),
                ),
                quota = quota(8),
            ),
        )
        val result = harness.repository.correct("Enviei a professora e os aluno", "request-2")

        assertIs<Result.Success<*>>(result)
        assertEquals(listOf("crase", "concordancia-verbal"), harness.reviewRepository.recordedTextCorrectionTopics)
        assertEquals(1, harness.quotaDao.uses.size)
        assertEquals("Enviei a professora e os aluno", harness.remote.text)
    }

    @Test
    fun networkTimeoutAndInvalidResponseFailuresDoNotConsumeQuota() = runTest {
        val failures = listOf(
            TextCorrectionError.NETWORK,
            TextCorrectionError.TIMEOUT,
            TextCorrectionError.INVALID_RESPONSE,
            TextCorrectionError.SERVICE_UNAVAILABLE,
        )
        for (failure in failures) {
            val harness = harness(failure = failure, initialUses = 2)
            val result = harness.repository.correct("Texto", "retry-key")

            assertEquals(Result.Failure(failure), result)
            assertEquals(2, harness.quotaDao.uses.size)
            assertEquals(emptyList(), harness.reviewRepository.recordedTextCorrectionTopics)
        }
    }

    @Test
    fun quotaBlocksTheEleventhRequestBeforeItReachesTheIntermediary() = runTest {
        val harness = harness(initialUses = TextCorrectionPolicy.DAILY_LIMIT)
        val result = harness.repository.correct("Texto", "request-11")

        assertEquals(Result.Failure(TextCorrectionError.DAILY_QUOTA_EXHAUSTED), result)
        assertEquals(0, harness.remote.calls)
        assertEquals(TextCorrectionPolicy.DAILY_LIMIT, harness.quotaDao.uses.size)
    }

    @Test
    fun profileIsRequiredToReadQuotaOrSendText() = runTest {
        val harness = harness(profile = null)

        assertEquals(Result.Failure(TextCorrectionError.PROFILE_NOT_STARTED), harness.repository.getDailyQuota())
        assertEquals(
            Result.Failure(TextCorrectionError.PROFILE_NOT_STARTED),
            harness.repository.correct("Texto", "request"),
        )
        assertEquals(0, harness.remote.calls)
    }

    @Test
    fun invalidInputNeverCallsTheServiceOrUsesQuota() = runTest {
        val harness = harness()

        assertEquals(
            Result.Failure(TextCorrectionError.EMPTY_TEXT),
            harness.repository.correct(" \n ", "request-empty"),
        )
        assertEquals(
            Result.Failure(TextCorrectionError.TEXT_TOO_LONG),
            harness.repository.correct("x".repeat(501), "request-long"),
        )
        assertEquals(0, harness.remote.calls)
        assertEquals(0, harness.quotaDao.uses.size)
    }

    private data class Harness(
        val repository: RoomTextCorrectionRepository,
        val quotaDao: FakeValidQuotaUseDao,
        val remote: FakeCorrectionRemote,
        val reviewRepository: FakeSpacedReviewRepository,
    )

    private fun harness(
        response: TextCorrectionOutcome = TextCorrectionOutcome(emptyList(), quota(9)),
        failure: TextCorrectionError? = null,
        initialUses: Int = 0,
        profile: ProfileEntity? = ProfileEntity("perfil-anonimo", null, 0),
    ): Harness {
        val now = 1_798_000_000_000L
        val timeZone = TimeZone.currentSystemDefault()
        val today = Instant.fromEpochMilliseconds(now).toLocalDateTime(timeZone).date.toEpochDays()
        val quotaDao = FakeValidQuotaUseDao(
            MutableList(initialUses) { index ->
                ValidQuotaUseEntity(localDateEpochDay = today, recordedAtEpochMillis = now - index)
            },
        )
        val remote = FakeCorrectionRemote(response, failure)
        val reviewRepository = FakeSpacedReviewRepository(emptyList())
        val repository = RoomTextCorrectionRepository(
            profileDao = FakeProfileDao(profile),
            quotaDao = quotaDao,
            remoteDataSource = remote,
            spacedReviewRepository = reviewRepository,
            clock = EpochMillisClock { now },
        )
        return Harness(repository, quotaDao, remote, reviewRepository)
    }

    private fun quota(remaining: Int) = TextCorrectionQuota(remaining, Long.MAX_VALUE)

    private class FakeProfileDao(var profile: ProfileEntity?) : ProfileDao {
        override suspend fun getLocalProfile(): ProfileEntity? = profile
        override suspend fun save(profile: ProfileEntity) { this.profile = profile }
    }

    private class FakeValidQuotaUseDao(
        val uses: MutableList<ValidQuotaUseEntity>,
    ) : ValidQuotaUseDao {
        override suspend fun record(use: ValidQuotaUseEntity) { uses += use }
        override suspend fun countForLocalDate(localDateEpochDay: Long): Long =
            uses.count { it.localDateEpochDay == localDateEpochDay }.toLong()
    }

    private class FakeCorrectionRemote(
        private val response: TextCorrectionOutcome,
        private val failure: TextCorrectionError?,
    ) : TextCorrectionRemoteDataSource {
        var calls = 0
        var text: String? = null
        var profileToken: String? = null
        var requestId: String? = null

        override suspend fun correct(
            text: String,
            anonymousProfileToken: String,
            requestId: String,
        ): Result<TextCorrectionOutcome, TextCorrectionError> {
            calls++
            this.text = text
            this.profileToken = anonymousProfileToken
            this.requestId = requestId
            return if (failure != null) Result.Failure(failure) else Result.Success(response)
        }
    }
}
