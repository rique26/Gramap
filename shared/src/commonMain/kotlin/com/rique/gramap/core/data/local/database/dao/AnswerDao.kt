package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rique.gramap.core.data.local.database.entity.AnswerEntity

@Dao
interface AnswerDao {
    @Query("SELECT * FROM answers WHERE attemptId = :attemptId ORDER BY answeredAtEpochMillis")
    suspend fun getForAttempt(attemptId: String): List<AnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(answer: AnswerEntity)
}
