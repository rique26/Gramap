package com.rique.gramap.di

import com.rique.gramap.core.data.local.database.AppDatabase
import com.rique.gramap.core.data.local.database.createAppDatabase
import com.rique.gramap.core.data.local.database.dao.LearningProgressDao
import com.rique.gramap.features.learning.data.AttemptIdFactory
import com.rique.gramap.features.learning.data.EpochMillisClock
import com.rique.gramap.features.learning.data.RoomLearningRepository
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningCatalog
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.random.Random
import kotlin.time.Clock
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

private val coreDataModule = module {
    single { createAppDatabase(get()) }
    single { get<AppDatabase>().learningProgressDao() }
}

private val learningDataModule = module {
    single<LearningCatalog> { PilotCatalog.content }
    single<EpochMillisClock> { EpochMillisClock { Clock.System.now().toEpochMilliseconds() } }
    single<AttemptIdFactory> {
        AttemptIdFactory { lessonId, now -> "$lessonId-$now-${Random.nextLong().toULong().toString(16)}" }
    }
    singleOf(::RoomLearningRepository) { bind<LearningRepository>() }
}

private val learningPresentationModule = module {
    viewModelOf(::LearningHomeViewModel)
    viewModel { parameters -> LessonPracticeViewModel(get(), parameters.get()) }
}

fun initKoin(appDeclaration: KoinAppDeclaration): KoinApplication = startKoin {
    appDeclaration()
    modules(platformModule, coreDataModule, learningDataModule, learningPresentationModule)
}

fun initKoin(): KoinApplication = initKoin {}
