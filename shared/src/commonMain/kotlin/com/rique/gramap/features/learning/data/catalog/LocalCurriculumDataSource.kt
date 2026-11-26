package com.rique.gramap.features.learning.data.catalog

import com.rique.gramap.features.learning.domain.model.LearningCatalog
import gramap.shared.generated.resources.Res
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val RELEASE_MANIFEST = "files/curriculum/release.json"

fun interface CurriculumDataSource {
    suspend fun load(): LearningCatalog
}

class LocalCurriculumDataSource : CurriculumDataSource {
    private val mutex = Mutex()
    private var catalog: LearningCatalog? = null

    override suspend fun load(): LearningCatalog = mutex.withLock {
        catalog ?: curriculumJson.decodeFromString<CurriculumManifest>(
            Res.readBytes(RELEASE_MANIFEST).decodeToString(),
        ).toCatalog().also { catalog = it }
    }
}
