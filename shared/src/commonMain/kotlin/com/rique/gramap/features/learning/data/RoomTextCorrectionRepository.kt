package com.rique.gramap.features.learning.data

import com.rique.gramap.core.data.local.database.dao.ProfileDao
import com.rique.gramap.core.data.local.database.dao.ValidQuotaUseDao
import com.rique.gramap.core.data.local.database.entity.ValidQuotaUseEntity
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionPolicy
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.domain.model.SpacedReviewPolicy
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRemoteDataSource
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.min

class RoomTextCorrectionRepository(
    private val profileDao: ProfileDao,
    private val quotaDao: ValidQuotaUseDao,
    private val remoteDataSource: TextCorrectionRemoteDataSource,
    private val spacedReviewRepository: SpacedReviewRepository,
    private val clock: EpochMillisClock,
) : TextCorrectionRepository {

    override suspend fun getDailyQuota(): Result<TextCorrectionQuota, TextCorrectionError> = safely {
        if (profileDao.getLocalProfile() == null) {
            return@safely Result.Failure(TextCorrectionError.PROFILE_NOT_STARTED)
        }
        Result.Success(localQuota())
    }

    override suspend fun correct(text: String, requestId: String): Result<TextCorrectionOutcome, TextCorrectionError> = safely {
        TextCorrectionPolicy.validateInput(text)?.let { return@safely Result.Failure(it) }
        if (requestId.isBlank()) return@safely Result.Failure(TextCorrectionError.INVALID_RESPONSE)
        val profile = profileDao.getLocalProfile()
            ?: return@safely Result.Failure(TextCorrectionError.PROFILE_NOT_STARTED)
        val requestStartedAtEpochMillis = clock.now()
        val quotaBefore = localQuota(requestStartedAtEpochMillis)
        if (quotaBefore.isExhausted) {
            return@safely Result.Failure(TextCorrectionError.DAILY_QUOTA_EXHAUSTED)
        }

        when (val remote = remoteDataSource.correct(text, profile.id, requestId)) {
            is Result.Failure -> remote
            is Result.Success -> {
                // A valid response consumes one local use, including an empty corrections list.
                val now = clock.now()
                quotaDao.record(
                    ValidQuotaUseEntity(
                        localDateEpochDay = localDateEpochDay(requestStartedAtEpochMillis),
                        recordedAtEpochMillis = now,
                    ),
                )

                for (correction in remote.data.corrections) {
                    when (spacedReviewRepository.recordTextCorrectionError(correction.topicId)) {
                        is Result.Success -> Unit
                        is Result.Failure -> return@safely Result.Failure(TextCorrectionError.STORAGE_FAILURE)
                    }
                }

                val remainingAfterLocalUse = (quotaBefore.remainingToday - 1).coerceAtLeast(0)
                Result.Success(
                    remote.data.copy(
                        quota = remote.data.quota.copy(
                            remainingToday = min(remainingAfterLocalUse, remote.data.quota.remainingToday),
                        ),
                    ),
                )
            }
        }
    }

    private suspend fun localQuota(now: Long = clock.now()): TextCorrectionQuota {
        val timeZone = TimeZone.currentSystemDefault()
        val epochDay = localDateEpochDay(now)
        val usedToday = quotaDao.countForLocalDate(epochDay).coerceAtMost(TextCorrectionPolicy.DAILY_LIMIT.toLong())
        return TextCorrectionQuota(
            remainingToday = (TextCorrectionPolicy.DAILY_LIMIT - usedToday.toInt()).coerceAtLeast(0),
            resetsAtEpochMillis = SpacedReviewPolicy.endOfLocalDayEpochMillis(now, timeZone) + 1L,
        )
    }

    private fun localDateEpochDay(epochMillis: Long): Long {
        val timeZone = TimeZone.currentSystemDefault()
        return Instant.fromEpochMilliseconds(epochMillis)
            .toLocalDateTime(timeZone)
            .date
            .toEpochDays()
    }

    private suspend fun <T> safely(block: suspend () -> Result<T, TextCorrectionError>): Result<T, TextCorrectionError> =
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.Failure(TextCorrectionError.STORAGE_FAILURE)
        }
}
