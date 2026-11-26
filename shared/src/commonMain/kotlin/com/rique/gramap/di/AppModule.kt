package com.rique.gramap.di

import com.rique.gramap.core.data.local.database.AppDatabase
import com.rique.gramap.core.data.local.database.createAppDatabase
import com.rique.gramap.core.data.local.database.dao.LearningProgressDao
import com.rique.gramap.core.data.local.database.dao.LearningErrorDao
import com.rique.gramap.core.data.local.database.dao.ProfileDao
import com.rique.gramap.core.data.local.database.dao.ValidQuotaUseDao
import com.rique.gramap.features.learning.data.AttemptIdFactory
import com.rique.gramap.features.learning.data.CorrectionServiceConfig
import com.rique.gramap.features.learning.data.EpochMillisClock
import com.rique.gramap.features.learning.data.KtorTextCorrectionRemoteDataSource
import com.rique.gramap.features.learning.data.RoomLearningRepository
import com.rique.gramap.features.learning.data.RoomTextCorrectionRepository
import com.rique.gramap.features.learning.data.createAnonymousProfileToken
import com.rique.gramap.features.learning.data.catalog.CurriculumDataSource
import com.rique.gramap.features.learning.data.catalog.LocalCurriculumDataSource
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRemoteDataSource
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRepository
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRequestIdFactory
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.LearningMapViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.random.Random
import kotlin.time.Clock
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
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
    single { get<AppDatabase>().learningErrorDao() }
    single<ProfileDao> { get<AppDatabase>().profileDao() }
    single<ValidQuotaUseDao> { get<AppDatabase>().validQuotaUseDao() }
    single { CorrectionServiceConfig(getKoin().getProperty("correctionBaseUrl", "")) }
    single {
        HttpClient {
            install(ContentNegotiation) { json() }
            install(HttpTimeout)
            expectSuccess = false
            // No Logging plugin: correction text and the anonymous bearer credential stay out of app logs.
        }
    }
}

private val learningDataModule = module {
    single<CurriculumDataSource> { LocalCurriculumDataSource() }
    single<EpochMillisClock> { EpochMillisClock { Clock.System.now().toEpochMilliseconds() } }
    single<AttemptIdFactory> {
        AttemptIdFactory { lessonId, now -> "$lessonId-$now-${Random.nextLong().toULong().toString(16)}" }
    }
    singleOf(::RoomLearningRepository) {
        bind<LearningRepository>()
        bind<SpacedReviewRepository>()
    }
    single<TextCorrectionRemoteDataSource> {
        KtorTextCorrectionRemoteDataSource(get(), get(), get())
    }
    single<TextCorrectionRepository> {
        RoomTextCorrectionRepository(get(), get(), get(), get(), get())
    }
    single<TextCorrectionRequestIdFactory> {
        TextCorrectionRequestIdFactory(::createAnonymousProfileToken)
    }
}

private val learningPresentationModule = module {
    viewModelOf(::LearningHomeViewModel)
    viewModelOf(::LearningMapViewModel)
    viewModelOf(::LearningStatisticsViewModel)
    viewModelOf(::ReviewTopicsViewModel)
    viewModelOf(::SpacedReviewQueueViewModel)
    viewModel { parameters -> SpacedReviewSessionViewModel(get(), parameters.getOrNull<String>()) }
    viewModel { parameters -> LessonPracticeViewModel(get(), parameters.get()) }
    viewModel {
        TextCorrectionViewModel(
            repository = get(),
            requestIdFactory = get(),
            topics = PilotCatalog.content.topics,
        )
    }
}

fun initKoin(appDeclaration: KoinAppDeclaration): KoinApplication = startKoin {
    appDeclaration()
    modules(platformModule, coreDataModule, learningDataModule, learningPresentationModule)
}

fun initKoin(): KoinApplication = initKoin {}
