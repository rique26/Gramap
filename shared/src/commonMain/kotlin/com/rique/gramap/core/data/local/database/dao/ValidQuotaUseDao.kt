package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.rique.gramap.core.data.local.database.entity.ValidQuotaUseEntity

@Dao
interface ValidQuotaUseDao {
    @Insert
    suspend fun record(use: ValidQuotaUseEntity)

    @Query("SELECT COUNT(*) FROM valid_quota_uses WHERE localDateEpochDay = :localDateEpochDay")
    suspend fun countForLocalDate(localDateEpochDay: Long): Long
}
