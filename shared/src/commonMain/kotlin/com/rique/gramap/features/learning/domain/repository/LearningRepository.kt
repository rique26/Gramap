package com.rique.gramap.features.learning.domain.repository

import com.rique.gramap.core.domain.EmptyResult
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LearningHome
import com.rique.gramap.features.learning.domain.model.LearningStatistics
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.LessonAnswer

interface LearningRepository {
    suspend fun getHome(): Result<LearningHome, LearningError>

    suspend fun getStatistics(): Result<LearningStatistics, LearningError>

    suspend fun startProfile(displayName: String?): EmptyResult<LearningError>

    suspend fun updateDisplayName(displayName: String?): EmptyResult<LearningError>

    suspend fun openLesson(lessonId: String): Result<LessonSession, LearningError>

    suspend fun submitAnswer(
        lessonId: String,
        attemptId: String,
        questionId: String,
        answer: LessonAnswer,
    ): Result<LessonAnswerFeedback, LearningError>

    suspend fun completeLesson(lessonId: String, attemptId: String): Result<LessonResult, LearningError>
}
