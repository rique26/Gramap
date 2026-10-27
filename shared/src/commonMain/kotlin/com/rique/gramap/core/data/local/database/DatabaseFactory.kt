package com.rique.gramap.core.data.local.database

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

fun createAppDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase =
    builder
        .addMigrations(AnswerPayloadMigration)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

private object AnswerPayloadMigration : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE answers_v2 (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, attemptId TEXT NOT NULL, lessonId TEXT NOT NULL, questionId TEXT NOT NULL, answerType TEXT NOT NULL, answerPayload TEXT NOT NULL, isCorrect INTEGER NOT NULL, answeredAtEpochMillis INTEGER NOT NULL)")
        connection.execSQL("INSERT INTO answers_v2 (id, attemptId, lessonId, questionId, answerType, answerPayload, isCorrect, answeredAtEpochMillis) SELECT id, attemptId, lessonId, questionId, 'CHOICE', CAST(selectedOptionIndex AS TEXT), isCorrect, answeredAtEpochMillis FROM answers")
        connection.execSQL("DROP TABLE answers")
        connection.execSQL("ALTER TABLE answers_v2 RENAME TO answers")
        connection.execSQL("CREATE UNIQUE INDEX index_answers_attemptId_questionId ON answers (attemptId, questionId)")
    }
}
