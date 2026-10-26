package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_items",
    indices = [Index(value = ["topicId", "fixedReviewQuestionId"], unique = true)],
)
data class ReviewItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: String,
    val fixedReviewQuestionId: String,
    val dueAtEpochMillis: Long,
    val intervalIndex: Int,
    val consecutiveCorrect: Int,
    val isActive: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
