package com.rique.gramap.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String?,
    val xpTotal: Long,
)
