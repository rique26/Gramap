package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rique.gramap.core.data.local.database.entity.LessonProgressEntity

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getByLesson(lessonId: String): LessonProgressEntity?

    @Query("SELECT * FROM lesson_progress WHERE currentAttemptId IS NOT NULL AND completedAtEpochMillis IS NULL LIMIT 1")
    suspend fun getInProgressLesson(): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(progress: LessonProgressEntity)
}
