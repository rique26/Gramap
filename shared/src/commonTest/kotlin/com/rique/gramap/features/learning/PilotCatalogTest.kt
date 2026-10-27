package com.rique.gramap.features.learning

import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.CatalogIssueCode
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.validate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Break vectors: empty/overlong lesson sizes; non-four-choice questions; invalid answer index;
 * duplicate identifiers/options; blank prompts/explanations; unknown and uncovered topics.
 */
class PilotCatalogTest {
    @Test
    fun bundledPilotCatalogMeetsLessonAndReviewRequirements() {
        assertTrue(PilotCatalog.content.validate().isEmpty())
        assertEquals(3, PilotCatalog.content.lessons.size)
        assertTrue(PilotCatalog.content.lessons.all { it.questions.size in 3..6 })
        assertEquals(
            PilotCatalog.content.lessons.flatMap { lesson -> lesson.questions }.map { it.topicId }.toSet(),
            PilotCatalog.content.reviewQuestions.map { it.topicId }.toSet(),
        )
    }

    @Test
    fun validatorRejectsMalformedQuestionAndOutOfRangeAnswer() {
        val lesson = PilotCatalog.content.lessons.first()
        val malformed = lesson.questions.first().copy(
            options = listOf("A", "A", " "),
            correctOptionIndex = 3,
            explanation = "",
        )
        val changedCatalog = PilotCatalog.content.copy(
            lessons = PilotCatalog.content.lessons.mapIndexed { index, item ->
                if (index == 0) item.copy(questions = listOf(malformed)) else item
            },
        )

        val codes = changedCatalog.validate().map { it.code }.toSet()
        assertTrue(CatalogIssueCode.INVALID_LESSON_QUESTION_COUNT in codes)
        assertTrue(CatalogIssueCode.INVALID_OPTION_COUNT in codes)
        assertTrue(CatalogIssueCode.DUPLICATE_OPTION in codes)
        assertTrue(CatalogIssueCode.BLANK_OPTION in codes)
        assertTrue(CatalogIssueCode.INVALID_CORRECT_OPTION_INDEX in codes)
        assertTrue(CatalogIssueCode.BLANK_EXPLANATION in codes)
    }

    @Test
    fun validatorRejectsMissingFixedReviewQuestionAndDuplicateQuestionIds() {
        val repeatedQuestion: CatalogQuestion = PilotCatalog.content.lessons.first().questions.first()
        val changedCatalog = PilotCatalog.content.copy(
            reviewQuestions = PilotCatalog.content.reviewQuestions.filterNot { it.topicId == "crase" },
            lessons = PilotCatalog.content.lessons.mapIndexed { index, lesson ->
                if (index == 1) lesson.copy(questions = lesson.questions + repeatedQuestion) else lesson
            },
        )

        val codes = changedCatalog.validate().map { it.code }.toSet()
        assertTrue(CatalogIssueCode.MISSING_REVIEW_QUESTION in codes)
        assertTrue(CatalogIssueCode.DUPLICATE_QUESTION_ID in codes)
    }

    @Test
    fun validatorRejectsQuestionWithUnknownTopic() {
        val changedCatalog = PilotCatalog.content.copy(
            lessons = PilotCatalog.content.lessons.mapIndexed { index, lesson ->
                if (index == 0) {
                    lesson.copy(questions = lesson.questions.mapIndexed { questionIndex, question ->
                        if (questionIndex == 0) question.copy(topicId = "topic-externo") else question
                    })
                } else lesson
            },
        )

        assertTrue(changedCatalog.validate().any { it.code == CatalogIssueCode.UNKNOWN_TOPIC })
    }

    @Test
    fun validatorAllowsMultipleFixedQuestionsForTheSameTopic() {
        val firstReviewQuestion = PilotCatalog.content.reviewQuestions.first()
        val secondReviewQuestion = firstReviewQuestion.copy(
            id = "${firstReviewQuestion.id}-extra",
            prompt = "${firstReviewQuestion.prompt} (variação fixa)",
        )

        val changedCatalog = PilotCatalog.content.copy(
            reviewQuestions = PilotCatalog.content.reviewQuestions + secondReviewQuestion,
        )

        assertTrue(changedCatalog.validate().isEmpty())
    }
}
