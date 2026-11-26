package com.rique.gramap.features.learning.data

import com.rique.gramap.core.data.local.database.dao.LearningProgressDao
import com.rique.gramap.core.data.local.database.dao.LearningErrorDao
import com.rique.gramap.core.data.local.database.entity.AnswerEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceOrigin
import com.rique.gramap.core.data.local.database.entity.ProfileEntity
import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.catalog.CurriculumDataSource
import com.rique.gramap.features.learning.domain.model.ConfirmedLessonAnswer
import com.rique.gramap.features.learning.domain.model.LearnerProfile
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LearningHome
import com.rique.gramap.features.learning.domain.model.LearningStatistics
import com.rique.gramap.features.learning.domain.model.LearningStatisticsPolicy
import com.rique.gramap.features.learning.domain.model.LearningProgressionPolicy
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonCompletionPolicy
import com.rique.gramap.features.learning.domain.model.LessonPracticePolicy
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.LessonStage
import com.rique.gramap.features.learning.domain.model.TopicErrorSummary
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.LearningCatalog
import com.rique.gramap.features.learning.domain.model.TopicReviewSession
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.SpacedReviewAnswerFeedback
import com.rique.gramap.features.learning.domain.model.SpacedReviewItem
import com.rique.gramap.features.learning.domain.model.SpacedReviewPolicy
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.datetime.TimeZone
import kotlin.random.Random
import kotlin.time.Clock

fun interface EpochMillisClock {
    fun now(): Long
}

fun interface AttemptIdFactory {
    fun create(lessonId: String, nowEpochMillis: Long): String
}

class RoomLearningRepository(
    private val dao: LearningProgressDao,
    private val reviewDao: LearningErrorDao,
    private val catalogSource: CurriculumDataSource,
    private val clock: EpochMillisClock = EpochMillisClock { Clock.System.now().toEpochMilliseconds() },
    private val attemptIdFactory: AttemptIdFactory = AttemptIdFactory { lessonId, now ->
        "$lessonId-$now-${Random.nextLong().toULong().toString(16)}"
    },
) : LearningRepository, SpacedReviewRepository {

    override suspend fun getHome(): Result<LearningHome, LearningError> = safely {
        val catalog = catalogSource.load()
        val profileEntity = localProfileWithAnonymousToken()
        val progressRows = dao.getAllProgress()
        val activeLessonId = progressRows.firstOrNull { it.currentAttemptId != null }?.lessonId
        val progressById = progressRows.associateBy { it.lessonId }
        val completedIds = progressRows
            .filter { it.completedAtEpochMillis != null }
            .mapTo(mutableSetOf()) { it.lessonId }
        val correctAnswers = progressRows.associate { row ->
            row.lessonId to (
                row.currentAttemptId?.let { attempt -> dao.getAnswers(attempt).count { it.isCorrect } }
                    ?: 0
                )
        }
        val stages = LearningProgressionPolicy.stages(
            lessons = catalog.lessons,
            completedLessonIds = completedIds,
            activeLessonId = activeLessonId,
            correctAnswersByLesson = correctAnswers,
            answeredQuestionsByLesson = progressRows.associate { row ->
                row.lessonId to row.currentQuestionIndex.coerceIn(0, catalog.publishedLesson(row.lessonId)?.questions?.size ?: 0)
            },
        ).map { stage ->
            val progress = progressById[stage.lesson.id]
            stage.copy(
                answeredQuestions = if (progress?.completedAtEpochMillis != null) {
                    // Older local progress can mark completion without retaining the final cursor.
                    // Completion itself guarantees that every exercise was answered.
                    stage.lesson.questions.size
                } else {
                    progress?.currentQuestionIndex?.coerceIn(0, stage.lesson.questions.size) ?: stage.answeredQuestions
                },
                correctAnswers = if (progress?.completedAtEpochMillis != null) {
                    // The durable answer history is retained; the first attempt score is the stable
                    // profile summary shown for a completed phase.
                    (progress.firstCompletionXp / LessonCompletionPolicy.XP_PER_CORRECT_ANSWER).toInt()
                } else stage.correctAnswers,
            )
        }
        val profile = profileEntity?.toLearnerProfile()
        Result.Success(
            LearningHome(
                profile = profile,
                stages = stages,
                continueLessonId = LearningProgressionPolicy.continuationLessonId(stages, activeLessonId),
                worlds = LearningProgressionPolicy.worldStages(catalog.worlds, stages),
            ),
        )
    }

    override suspend fun getStatistics(): Result<LearningStatistics, LearningError> = safely {
        val catalog = catalogSource.load()
        val profile = dao.getLocalProfile()
        val completedLessonIds = dao.getAllProgress()
            .filter { it.completedAtEpochMillis != null }
            .mapTo(mutableSetOf()) { it.lessonId }
        val errorOccurrencesByTopic = reviewDao.getOccurrenceCountsByTopic()
            .associate { it.topicId to it.occurrenceCount }
        Result.Success(
            LearningStatisticsPolicy.build(
                catalog = catalog,
                completedLessonIds = completedLessonIds,
                xpTotal = profile?.xpTotal ?: 0L,
                errorOccurrencesByTopic = errorOccurrencesByTopic,
            ),
        )
    }

    override suspend fun startProfile(displayName: String?): EmptyResult<LearningError> = safely {
        val existing = dao.getLocalProfile()
        if (existing == null) {
            dao.saveProfile(
                ProfileEntity(
                    id = createAnonymousProfileToken(),
                    displayName = displayName.normalizeDisplayName(),
                    xpTotal = 0,
                ),
            )
        } else {
            val upgraded = existing.withAnonymousToken()
            if (displayName.normalizeDisplayName() != null) {
                dao.saveProfile(upgraded.copy(displayName = displayName.normalizeDisplayName()))
            } else if (upgraded != existing) {
                dao.saveProfile(upgraded)
            }
        }
        Result.Success(Unit)
    }

    override suspend fun updateDisplayName(displayName: String?): EmptyResult<LearningError> = safely {
        val profile = localProfileWithAnonymousToken() ?: return@safely Result.Failure(LearningError.PROFILE_NOT_STARTED)
        dao.saveProfile(profile.copy(displayName = displayName.normalizeDisplayName()))
        Result.Success(Unit)
    }

    override suspend fun openLesson(lessonId: String): Result<LessonSession, LearningError> = safely {
        val catalog = catalogSource.load()
        if (dao.getLocalProfile() == null) return@safely Result.Failure(LearningError.PROFILE_NOT_STARTED)

        val allProgress = dao.getAllProgress()
        val active = allProgress.firstOrNull { it.currentAttemptId != null }
        val pending = active?.takeIf { it.lessonId == lessonId }?.currentAttemptId
        val published = catalog.publishedLesson(lessonId)
        if (pending == null) {
            if (published == null) return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
            val completedIds = allProgress.filter { it.completedAtEpochMillis != null }.mapTo(mutableSetOf()) { it.lessonId }
            val stages = LearningProgressionPolicy.stages(catalog.lessons, completedIds, active?.lessonId)
            val worlds = LearningProgressionPolicy.worldStages(catalog.worlds, stages)
            if (!LearningProgressionPolicy.canOpen(lessonId, stages, worlds)) {
                return@safely Result.Failure(LearningError.LESSON_LOCKED)
            }
            if (active != null) return@safely Result.Failure(LearningError.ANOTHER_LESSON_IN_PROGRESS)
        }

        val now = clock.now()
        val attemptId = pending ?: attemptIdFactory.create(lessonId, now)
        val progress = dao.beginAttempt(lessonId, attemptId, now, published?.version ?: 1)
            ?: return@safely Result.Failure(LearningError.ANOTHER_LESSON_IN_PROGRESS)
        val currentAttemptId = progress.currentAttemptId
            ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val lesson = catalog.lessonForAttempt(lessonId, currentAttemptId)
            ?: return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
        val answers = dao.getAnswers(currentAttemptId).map { it.toConfirmedAnswer() }
        Result.Success(
            LessonSession(
                lesson = lesson,
                topicNames = catalog.topics.associate { it.id to it.name },
                attemptId = currentAttemptId,
                currentQuestionIndex = progress.currentQuestionIndex.coerceIn(0, lesson.questions.size),
                confirmedAnswers = answers,
            ),
        )
    }

    override suspend fun submitAnswer(
        lessonId: String,
        attemptId: String,
        questionId: String,
        answer: LessonAnswer,
    ): Result<LessonAnswerFeedback, LearningError> = safely {
        val catalog = catalogSource.load()
        val lesson = catalog.lessonForAttempt(lessonId, attemptId)
            ?: return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
        val questionIndex = lesson.questions.indexOfFirst { it.id == questionId }
        val question = lesson.questions.getOrNull(questionIndex)
            ?: return@safely Result.Failure(LearningError.INVALID_OPTION)
        val alreadySaved = dao.getAnswer(attemptId, questionId)
        if (alreadySaved != null) return@safely LessonPracticePolicy.feedback(question, alreadySaved.toLessonAnswer())

        val now = clock.now()
        val answerFeedback = when (val validation = LessonPracticePolicy.feedback(question, answer)) {
            is Result.Success -> validation.data
            is Result.Failure -> return@safely validation
        }
        val isCorrect = answerFeedback.isCorrect
        val reviewQuestionId = catalog.practiceReview(lesson, question)?.id
        val occurrence = if (isCorrect) null else {
            ErrorOccurrenceEntity(
                origin = ErrorOccurrenceOrigin.LESSON,
                lessonId = lessonId,
                questionId = question.id,
                topicId = question.topicId,
                occurredAtEpochMillis = now,
            )
        }
        val saved = dao.recordAnswer(
            answer = AnswerEntity(
                attemptId = attemptId,
                lessonId = lessonId,
                questionId = question.id,
                answerType = answer.typeName(),
                answerPayload = answer.toPayload(),
                isCorrect = isCorrect,
                answeredAtEpochMillis = now,
            ),
            questionIndex = questionIndex,
            occurrence = occurrence,
            fixedReviewQuestionId = if (isCorrect) null else reviewQuestionId,
            firstDueAtEpochMillis = SpacedReviewPolicy.afterIncorrectAnswer(
                now,
                TimeZone.currentSystemDefault(),
            ).dueAtEpochMillis,
        ) ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        LessonPracticePolicy.feedback(question, saved.toLessonAnswer())
    }

    override suspend fun completeLesson(
        lessonId: String,
        attemptId: String,
    ): Result<LessonResult, LearningError> = safely {
        val catalog = catalogSource.load()
        val lesson = catalog.lessonForAttempt(lessonId, attemptId)
            ?: return@safely Result.Failure(LearningError.UNKNOWN_LESSON)
        val progress = dao.getProgress(lessonId)
            ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val answers = dao.getAnswers(attemptId)
        if (answers.size != lesson.questions.size || answers.any { it.lessonId != lessonId }) {
            return@safely Result.Failure(LearningError.ANSWERS_INCOMPLETE)
        }
        val expectedXp = LessonCompletionPolicy.reward(
            activeAttemptId = progress.currentAttemptId,
            requestedAttemptId = attemptId,
            firstCompletedAtEpochMillis = progress.completedAtEpochMillis,
            correctAnswers = answers.count { it.isCorrect },
        ).xpAwarded
        val snapshot = dao.completeAttempt(
            lessonId = lessonId,
            attemptId = attemptId,
            totalQuestions = lesson.questions.size,
            completedAtEpochMillis = clock.now(),
            expectedFirstCompletionXp = expectedXp,
        ) ?: return@safely Result.Failure(LearningError.LESSON_NOT_IN_PROGRESS)
        val answerById = answers.associateBy { it.questionId }
        val errorCounts = lesson.questions
            .filter { question -> answerById[question.id]?.isCorrect == false }
            .groupingBy { it.topicId }
            .eachCount()
        val topicNames = catalog.topics.associate { it.id to it.name }
        Result.Success(
            LessonResult(
                lessonId = lessonId,
                correctAnswers = answers.count { it.isCorrect },
                totalQuestions = lesson.questions.size,
                incorrectAnswers = answers.count { !it.isCorrect },
                xpAwarded = snapshot.xpAwarded,
                xpTotal = snapshot.profile.xpTotal,
                errorsByTopic = errorCounts.map { (topicId, count) ->
                    TopicErrorSummary(topicId, topicNames[topicId].orEmpty(), count)
                }.sortedWith(compareByDescending<TopicErrorSummary> { it.occurrenceCount }.thenBy { it.topicName }),
            ),
        )
    }

    override suspend fun getReviewTopics(): Result<List<GrammarTopic>, LearningError> = safely {
        val catalog = catalogSource.load()
        Result.Success(catalog.topics.filter { it.id in catalog.topicReviewQuestions })
    }

    override suspend fun getTopicReviewSession(topicId: String): Result<TopicReviewSession, LearningError> = safely {
        val catalog = catalogSource.load()
        val topic = catalog.topics.firstOrNull { it.id == topicId }
            ?: return@safely Result.Failure(LearningError.UNKNOWN_TOPIC)
        val questions = catalog.topicReviewQuestions[topicId]
            ?: return@safely Result.Failure(LearningError.UNKNOWN_TOPIC)
        Result.Success(
            TopicReviewSession(
                topic = topic,
                questions = questions.shuffled().take(TopicReviewSession.QUESTION_LIMIT).map { it.question },
            ),
        )
    }

    override suspend fun submitTopicReviewAnswer(
        topicId: String,
        questionId: String,
        selectedOptionIndex: Int,
    ): Result<SpacedReviewAnswerFeedback, LearningError> = safely {
        val catalog = catalogSource.load()
        if (dao.getLocalProfile() == null) return@safely Result.Failure(LearningError.PROFILE_NOT_STARTED)
        val item = catalog.topicReviewQuestions[topicId]?.firstOrNull { it.question.id == questionId }
            ?: return@safely Result.Failure(LearningError.REVIEW_ITEM_UNAVAILABLE)
        val question = item.question
        val feedback = when (val result = LessonPracticePolicy.feedback(question, selectedOptionIndex)) {
            is Result.Success -> result.data
            is Result.Failure -> return@safely result
        }
        if (!feedback.isCorrect) {
            val now = clock.now()
            reviewDao.recordIncorrectAnswer(
                occurrence = ErrorOccurrenceEntity(
                    origin = ErrorOccurrenceOrigin.TOPIC_REVIEW,
                    lessonId = null,
                    questionId = question.id,
                    topicId = topicId,
                    occurredAtEpochMillis = now,
                ),
                fixedReviewQuestionId = item.followUp.id,
                firstDueAtEpochMillis = SpacedReviewPolicy.afterIncorrectAnswer(
                    now,
                    TimeZone.currentSystemDefault(),
                ).dueAtEpochMillis,
            )
        }

        Result.Success(
            SpacedReviewAnswerFeedback(
                isCorrect = feedback.isCorrect,
                correctOptionIndex = question.correctOptionIndex,
                explanation = feedback.explanation,
            ),
        )
    }

    override suspend fun getDueReviewItems(): Result<List<SpacedReviewItem>, LearningError> = safely {
        val catalog = catalogSource.load()
        val now = clock.now()
        val timeZone = TimeZone.currentSystemDefault()
        val rows = reviewDao.getDueReviewItems(
            throughEpochMillis = SpacedReviewPolicy.endOfLocalDayEpochMillis(now, timeZone),
        )
        val topicNames = catalog.topics.associate { it.id to it.name }
        val items = rows.map { row ->
            val question = catalog.reviewQuestion(row.topicId, row.fixedReviewQuestionId) ?: return@safely Result.Failure(LearningError.UNKNOWN_TOPIC)
            SpacedReviewItem(
                id = row.id,
                topicId = row.topicId,
                topicName = topicNames[row.topicId] ?: row.topicId,
                question = question,
                dueAtEpochMillis = row.dueAtEpochMillis,
                consecutiveCorrect = row.consecutiveCorrect,
            )
        }
        Result.Success(items)
    }

    override suspend fun getNextReviewDueAt(): Result<Long?, LearningError> = safely {
        val through = SpacedReviewPolicy.endOfLocalDayEpochMillis(clock.now(), TimeZone.currentSystemDefault())
        Result.Success(reviewDao.getNextReviewDueAt(through))
    }

    override suspend fun submitReviewAnswer(
        reviewItemId: Long,
        selectedOptionIndex: Int,
    ): Result<SpacedReviewAnswerFeedback, LearningError> = safely {
        val catalog = catalogSource.load()
        val now = clock.now()
        val timeZone = TimeZone.currentSystemDefault()
        val throughEpochMillis = SpacedReviewPolicy.endOfLocalDayEpochMillis(now, timeZone)
        val row = reviewDao.findReviewItemById(reviewItemId)
            ?.takeIf { it.isActive && it.dueAtEpochMillis <= throughEpochMillis }
            ?: return@safely Result.Failure(LearningError.REVIEW_ITEM_UNAVAILABLE)
        val question = catalog.reviewQuestion(row.topicId, row.fixedReviewQuestionId) ?: return@safely Result.Failure(LearningError.UNKNOWN_TOPIC)
        val feedback = when (val result = LessonPracticePolicy.feedback(question, selectedOptionIndex)) {
            is Result.Success -> result.data
            is Result.Failure -> return@safely result
        }
        val updated = reviewDao.recordReviewAnswer(
            reviewItemId = reviewItemId,
            isCorrect = feedback.isCorrect,
            answeredAtEpochMillis = now,
            throughEpochMillis = throughEpochMillis,
            firstDueAtEpochMillis = SpacedReviewPolicy.afterIncorrectAnswer(now, timeZone).dueAtEpochMillis,
        ) ?: return@safely Result.Failure(LearningError.REVIEW_ITEM_UNAVAILABLE)

        Result.Success(
            SpacedReviewAnswerFeedback(
                isCorrect = feedback.isCorrect,
                correctOptionIndex = question.correctOptionIndex,
                explanation = feedback.explanation,
            ),
        )
    }

    override suspend fun recordTextCorrectionError(topicId: String): EmptyResult<LearningError> = safely {
        val catalog = catalogSource.load()
        if (dao.getLocalProfile() == null) return@safely Result.Failure(LearningError.PROFILE_NOT_STARTED)
        val question = catalog.preferredReview(topicId)
            ?: return@safely Result.Failure(LearningError.UNKNOWN_TOPIC)
        val now = clock.now()
        val timeZone = TimeZone.currentSystemDefault()
        reviewDao.recordIncorrectAnswer(
            occurrence = ErrorOccurrenceEntity(
                origin = ErrorOccurrenceOrigin.TEXT_CORRECTION,
                lessonId = null,
                questionId = question.id,
                topicId = topicId,
                occurredAtEpochMillis = now,
            ),
            fixedReviewQuestionId = question.id,
            firstDueAtEpochMillis = SpacedReviewPolicy.afterIncorrectAnswer(now, timeZone).dueAtEpochMillis,
        )
        Result.Success(Unit)
    }

    private suspend fun LearningCatalog.lessonForAttempt(lessonId: String, attemptId: String) =
        lessonVersion(lessonId, dao.getAttemptContent(attemptId, lessonId)?.lessonVersion ?: 1)

    private suspend fun <T> safely(block: suspend () -> Result<T, LearningError>): Result<T, LearningError> =
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.Failure(LearningError.STORAGE_FAILURE)
        }

    private fun String?.normalizeDisplayName(): String? = this?.trim()?.takeIf(String::isNotEmpty)

    private suspend fun localProfileWithAnonymousToken(): ProfileEntity? = dao.getLocalProfile()?.let { profile ->
        profile.withAnonymousToken().also { upgraded ->
            if (upgraded != profile) dao.saveProfile(upgraded)
        }
    }

    private fun ProfileEntity.withAnonymousToken(): ProfileEntity =
        if (id == LEGACY_PROFILE_ID) copy(id = createAnonymousProfileToken()) else this

    private fun ProfileEntity.toLearnerProfile() = LearnerProfile(
        id = id,
        displayName = displayName,
        level = LearningProgressionPolicy.levelForXp(xpTotal),
        xpTotal = xpTotal,
    )

    private fun AnswerEntity.toConfirmedAnswer() = ConfirmedLessonAnswer(
        questionId = questionId,
        answer = toLessonAnswer(),
        isCorrect = isCorrect,
    )

    private fun AnswerEntity.toLessonAnswer(): LessonAnswer = when (answerType) {
        "CHOICE" -> LessonAnswer.Choice(Json.parseToJsonElement(answerPayload).let { (it as JsonPrimitive).int })
        "PHRASE" -> LessonAnswer.Phrase((Json.parseToJsonElement(answerPayload) as JsonArray).map { (it as JsonPrimitive).content })
        "ERROR_SPAN" -> LessonAnswer.ErrorSpan((Json.parseToJsonElement(answerPayload) as JsonPrimitive).content)
        else -> error("Unknown persisted answer type")
    }

    private fun LessonAnswer.typeName(): String = when (this) {
        is LessonAnswer.Choice -> "CHOICE"
        is LessonAnswer.Phrase -> "PHRASE"
        is LessonAnswer.ErrorSpan -> "ERROR_SPAN"
    }

    private fun LessonAnswer.toPayload(): String = when (this) {
        is LessonAnswer.Choice -> JsonPrimitive(optionIndex).toString()
        is LessonAnswer.Phrase -> JsonArray(pieceIds.map(::JsonPrimitive)).toString()
        is LessonAnswer.ErrorSpan -> JsonPrimitive(spanId).toString()
    }

    private companion object {
        const val LEGACY_PROFILE_ID = "local-profile"
    }
}
