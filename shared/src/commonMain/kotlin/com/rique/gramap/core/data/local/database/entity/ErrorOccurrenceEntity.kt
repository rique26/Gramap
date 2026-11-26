package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

object ErrorOccurrenceOrigin {
    const val LESSON = "LESSON"
    const val TEXT_CORRECTION = "TEXT_CORRECTION"
    const val REVIEW = "REVIEW"
    const val TOPIC_REVIEW = "TOPIC_REVIEW"
}

/** Uma linha por erro para manter as contagens estatísticas independentes da fila deduplicada. */
@Entity(tableName = "error_occurrences")
data class ErrorOccurrenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val origin: String,
    val lessonId: String?,
    /** ID da questão no catálogo, nunca um trecho ou derivação do texto enviado. */
    val questionId: String,
    val topicId: String,
    val occurredAtEpochMillis: Long,
)
