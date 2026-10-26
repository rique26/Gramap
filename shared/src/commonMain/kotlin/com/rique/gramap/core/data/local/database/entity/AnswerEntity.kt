package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "answers",
    indices = [Index(value = ["attemptId", "questionId"], unique = true)],
)
data class AnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attemptId: String,
    val lessonId: String,
    val questionId: String,
    val selectedOptionIndex: Int,
    val isCorrect: Boolean,
    val answeredAtEpochMillis: Long,
)
