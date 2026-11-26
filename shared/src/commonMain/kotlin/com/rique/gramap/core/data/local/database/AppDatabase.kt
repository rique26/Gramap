package com.rique.gramap.core.data.local.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.rique.gramap.core.data.local.database.dao.AnswerDao
import com.rique.gramap.core.data.local.database.dao.LearningErrorDao
import com.rique.gramap.core.data.local.database.dao.LessonProgressDao
import com.rique.gramap.core.data.local.database.dao.LearningProgressDao
import com.rique.gramap.core.data.local.database.dao.ProfileDao
import com.rique.gramap.core.data.local.database.dao.ValidQuotaUseDao
import com.rique.gramap.core.data.local.database.entity.AnswerEntity
import com.rique.gramap.core.data.local.database.entity.AttemptContentEntity
import com.rique.gramap.core.data.local.database.entity.ErrorOccurrenceEntity
import com.rique.gramap.core.data.local.database.entity.LessonProgressEntity
import com.rique.gramap.core.data.local.database.entity.ProfileEntity
import com.rique.gramap.core.data.local.database.entity.ReviewItemEntity
import com.rique.gramap.core.data.local.database.entity.ValidQuotaUseEntity

@Database(
    entities = [
        ProfileEntity::class,
        LessonProgressEntity::class,
        AnswerEntity::class,
        AttemptContentEntity::class,
        ErrorOccurrenceEntity::class,
        ReviewItemEntity::class,
        ValidQuotaUseEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@ConstructedBy(GramapDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun answerDao(): AnswerDao
    abstract fun learningErrorDao(): LearningErrorDao
    abstract fun validQuotaUseDao(): ValidQuotaUseDao
}

@Suppress("KotlinNoActualForExpect")
expect object GramapDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
