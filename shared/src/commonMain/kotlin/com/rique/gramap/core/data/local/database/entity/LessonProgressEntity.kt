package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val currentAttemptId: String?,
    val currentQuestionIndex: Int,
    val startedAtEpochMillis: Long?,
    val completedAtEpochMillis: Long?,
    val firstCompletionXp: Long,
)
