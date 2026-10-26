package com.rique.gramap.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rique.gramap.core.data.local.database.entity.ProfileEntity

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profiles LIMIT 1")
    suspend fun getLocalProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: ProfileEntity)
}
