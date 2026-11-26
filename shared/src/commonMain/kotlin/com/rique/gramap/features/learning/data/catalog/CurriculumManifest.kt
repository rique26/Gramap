package com.rique.gramap.features.learning.data.catalog

import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.CurriculumPhase
import com.rique.gramap.features.learning.domain.model.CurriculumWorld
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.model.ErrorHuntSpan
import com.rique.gramap.features.learning.domain.model.FOUNDATION_WORLD_ID
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.LearningCatalog
import com.rique.gramap.features.learning.domain.model.LessonExercise
import com.rique.gramap.features.learning.domain.model.LessonIntroduction
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.model.PhrasePiece
import com.rique.gramap.features.learning.domain.model.CurriculumLesson
import com.rique.gramap.features.learning.domain.model.validate
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class CurriculumManifest(
    val schemaVersion: Int,
    val batches: List<CurriculumBatch>,
)

@Serializable
internal data class CurriculumBatch(
    val id: String,
    val version: Int,
    val world: WorldContent,
    val topics: List<TopicContent>,
    val approval: EditorialApproval? = null,
)

@Serializable
internal data class EditorialApproval(
    val version: Int,
    val author: String,
    val reviewer: String,
    val approver: String,
    val date: LocalDate,
    val references: List<String>,
)

@Serializable
internal data class TopicContent(val id: String, val name: String)

@Serializable
internal data class WorldContent(
    val id: String,
    val title: String,
    val theme: String,
    val schoolYear: Int,
    val order: Int,
    val phases: List<PhaseContent>,
)

@Serializable
internal data class PhaseContent(
    val id: String,
    val title: String,
    val order: Int,
    val prerequisitePhaseId: String?,
    val lessons: List<LessonContent>,
)

@Serializable
internal data class LessonContent(
    val id: String,
    val version: Int,
    val editorialCode: String,
    val title: String,
    val order: Int,
    val objectiveAndTheory: String,
    val example: String,
    val practice: List<ExerciseContent>,
    val reviewQuestionId: String,
    val review: ChoiceContent,
)

@Serializable
internal data class SegmentContent(val id: String, val text: String)

@Serializable
internal sealed interface ExerciseContent {
    val id: String
    val prompt: String
    val topicId: String
    val explanation: String
}

@Serializable
@SerialName("choice")
internal data class ChoiceContent(
    override val id: String,
    override val prompt: String,
    override val topicId: String,
    override val explanation: String,
    val options: List<String>,
    val correctOptionIndex: Int,
) : ExerciseContent

@Serializable
@SerialName("phrase")
internal data class PhraseContent(
    override val id: String,
    override val prompt: String,
    override val topicId: String,
    override val explanation: String,
    val pieces: List<SegmentContent>,
    val correctPieceIds: List<String>,
) : ExerciseContent

@Serializable
@SerialName("errorHunt")
internal data class ErrorHuntContent(
    override val id: String,
    override val prompt: String,
    override val topicId: String,
    override val explanation: String,
    val spans: List<SegmentContent>,
    val targetSpanId: String,
    val correction: String,
) : ExerciseContent

internal val curriculumJson = Json { classDiscriminator = "format" }

internal fun CurriculumManifest.toCatalog(): LearningCatalog {
    require(schemaVersion == 1) { "Versão de esquema do currículo: $schemaVersion" }
    val pilot = PilotCatalog.content
    if (batches.isEmpty()) return pilot

    val topics = pilot.topics.associateBy { it.id }.toMutableMap()
    val versions = pilot.lessons.associateBy { it.id to it.version }.toMutableMap()
    val currentVersions = pilot.lessons.associate { it.id to it.version }.toMutableMap()
    val reviews = pilot.reviewQuestions.associateBy { it.id }.toMutableMap()
    val contentOwners = mutableMapOf<String, Pair<String, LessonExercise>>()
    pilot.lessons.forEach { lesson ->
        lesson.questions.forEach { contentOwners[it.id] = lesson.id to it }
    }
    pilot.reviewQuestions.forEach { contentOwners[it.id] = it.id to it }
    val worlds = linkedMapOf<String, WorldContent>()
    val batchVersions = mutableMapOf<String, Int>()

    for (batch in batches) {
        batch.validateApproval()
        val previousBatchVersion = batchVersions.put(batch.id, batch.version)
        require(batch.version > (previousBatchVersion ?: 0)) { "${batch.id}: ordem das versões do lote" }
        require(batch.id == batch.world.id) { "${batch.id}: ID do lote difere do mundo" }
        require(batch.topics.map { it.id }.distinct().size == batch.topics.size) { "${batch.id}: tópicos repetidos" }
        batch.topics.forEach { topic ->
            val entry = GrammarTopic(topic.id, topic.name)
            val previous = topics.put(topic.id, entry)
            require(previous == null || previous == entry) { "${topic.id}: tópico alterado" }
        }

        val world = batch.world
        require(world.id.isNotBlank() && world.title.isNotBlank() && world.theme.isNotBlank() &&
            world.schoolYear in 1..3 && world.order > 0 && world.phases.isNotEmpty()) { "${world.id}: mundo inválido" }
        val previousWorld = worlds.put(world.id, world)
        if (previousWorld != null) {
            val currentPhaseIds = world.phases.mapTo(mutableSetOf(), PhaseContent::id)
            val currentLessonIds = world.phases.flatMap { it.lessons }.mapTo(mutableSetOf(), LessonContent::id)
            require(previousWorld.phases.all { it.id in currentPhaseIds } &&
                previousWorld.phases.flatMap { it.lessons }.all { it.id in currentLessonIds }) {
                "${world.id}: fase ou lição já publicada ausente"
            }
        }
        world.phases.requireOrder(PhaseContent::order, world.id)
        val batchLessons = mutableListOf<CurriculumLesson>()
        val batchReviewIds = mutableSetOf<String>()
        for (phase in world.phases) {
            require(phase.id.isNotBlank() && phase.title.isNotBlank() && phase.lessons.size == 3) {
                "${world.id}/${phase.id}: fase incompleta"
            }
            phase.lessons.requireOrder(LessonContent::order, phase.id)
            for (lesson in phase.lessons) {
                val path = "${phase.id}/${lesson.id}"
                require(lesson.editorialCode.isNotBlank() && lesson.objectiveAndTheory.isNotBlank() &&
                    lesson.example.isNotBlank() && lesson.practice.size == 6) { "$path: lição incompleta" }
                require(lesson.id == legacyLessonIds[lesson.editorialCode] || lesson.id !in legacyLessonIds.values) {
                    "$path: lugar editorial incompatível com o ID legado"
                }
                require(legacyLessonIds[lesson.editorialCode]?.let { it == lesson.id } != false) {
                    "$path: ID legado ausente"
                }
                val review = lesson.review.toDomain()
                require(lesson.reviewQuestionId == review.id) { "$path: revisão ausente ${lesson.reviewQuestionId}" }
                val practice = lesson.practice.map { it.toDomain() }
                require(practice.all { it.topicId == review.topicId && it.prompt.trim() != review.prompt.trim() }) {
                    "$path: revisão ${review.id} deve ser inédita e usar o tópico da prática"
                }
                require(batchReviewIds.add(review.id)) { "$path: revisão repetida ${review.id}" }
                val mapped = CurriculumLesson(
                    id = lesson.id,
                    title = lesson.title,
                    theme = world.title,
                    questions = practice,
                    version = lesson.version,
                    introduction = LessonIntroduction(lesson.objectiveAndTheory, lesson.example),
                    reviewQuestionId = review.id,
                )
                val latestVersion = currentVersions[lesson.id] ?: 0
                val previous = versions[lesson.id to lesson.version]
                require(lesson.version > latestVersion || (lesson.version == latestVersion && previous == mapped)) {
                    "$path: versão de lição inválida ou conteúdo alterado sem nova versão"
                }
                for (exercise in practice + review) {
                    val entry = lesson.id to exercise
                    val old = contentOwners.put(exercise.id, entry)
                    require(old == null || old == entry) { "$path: ID de exercício já utilizado ${exercise.id}" }
                }
                reviews[review.id] = review
                versions[lesson.id to lesson.version] = mapped
                currentVersions[lesson.id] = lesson.version
                batchLessons += mapped
            }
        }
        val issues = LearningCatalog(topics.values.toList(), batchLessons, batchReviewIds.map(reviews::getValue)).validate()
        require(issues.isEmpty()) { "${batch.id}: ${issues.joinToString()}" }
    }

    val orderedWorlds = worlds.values.sortedBy { it.order }
    orderedWorlds.requireOrder(WorldContent::order, "mundos")
    require(orderedWorlds.first().id == FOUNDATION_WORLD_ID) { "O Alicerce deve abrir a trilha publicada" }
    val phases = orderedWorlds.flatMap { it.phases.sortedBy(PhaseContent::order) }
    require(phases.map { it.id }.distinct().size == phases.size) { "Fases repetidas no currículo" }
    phases.forEachIndexed { index, phase ->
        require(phase.prerequisitePhaseId == phases.getOrNull(index - 1)?.id) {
            "${phase.id}: pré-requisito inválido ${phase.prerequisitePhaseId}"
        }
    }
    val orderedLessons = phases.flatMap { it.lessons.sortedBy(LessonContent::order) }
    require(orderedLessons.map { it.id }.distinct().size == orderedLessons.size) { "Lições repetidas no currículo" }
    require(orderedLessons.map { it.editorialCode }.distinct().size == orderedLessons.size) { "Fichas repetidas no currículo" }
    val published = orderedLessons.map { versions.getValue(it.id to it.version) }

    return LearningCatalog(
        topics = topics.values.toList(),
        lessons = published,
        reviewQuestions = reviews.values.toList(),
        worlds = orderedWorlds.map { world ->
            CurriculumWorld(world.id, world.title, world.theme, world.schoolYear, world.phases.sortedBy(PhaseContent::order).map {
                CurriculumPhase(it.id, it.title, it.lessons.sortedBy(LessonContent::order).map(LessonContent::id), it.prerequisitePhaseId)
            })
        },
        historicalLessons = versions.values - published.toSet(),
        preferredReviewByTopic = pilot.preferredReviewByTopic,
    )
}

private val legacyLessonIds = mapOf(
    "m01-f04-l03" to "alicerce-acentuacao",
    "m03-f09-l01" to "alicerce-concordancia-verbal",
    "m03-f11-l02" to "alicerce-crase",
)

private fun CurriculumBatch.validateApproval() {
    val record = requireNotNull(approval) { "$id: lote sem aprovação editorial" }
    require(version > 0 && record.version == version && record.author.isNotBlank() &&
        record.reviewer.isNotBlank() && record.reviewer.trim().lowercase() != record.author.trim().lowercase() &&
        record.approver.isNotBlank() && record.references.isNotEmpty() && record.references.none(String::isBlank)) {
        "$id: registro editorial incompleto ou incompatível com a versão $version"
    }
}

private fun <T> List<T>.requireOrder(order: (T) -> Int, path: String) {
    require(map(order).sorted() == (1..size).toList()) { "$path: ordem inválida" }
}

private fun ExerciseContent.toDomain(): LessonExercise = when (this) {
    is ChoiceContent -> toDomain()
    is PhraseContent -> PhraseBuildingExercise(id, prompt, pieces.map { PhrasePiece(it.id, it.text) }, correctPieceIds, topicId, explanation)
    is ErrorHuntContent -> ErrorHuntExercise(id, prompt, spans.map { ErrorHuntSpan(it.id, it.text) }, targetSpanId, correction, topicId, explanation)
}

private fun ChoiceContent.toDomain() = CatalogQuestion(id, prompt, options, correctOptionIndex, topicId, explanation)
