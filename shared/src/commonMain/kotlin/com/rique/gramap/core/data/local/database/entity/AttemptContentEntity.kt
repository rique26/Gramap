package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attempt_content")
data class AttemptContentEntity(
    @PrimaryKey val attemptId: String,
    val lessonId: String,
    val lessonVersion: Int,
)
