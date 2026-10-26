package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "valid_quota_uses",
    indices = [Index(value = ["localDateEpochDay"])],
)
data class ValidQuotaUseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val localDateEpochDay: Long,
    val recordedAtEpochMillis: Long,
)
