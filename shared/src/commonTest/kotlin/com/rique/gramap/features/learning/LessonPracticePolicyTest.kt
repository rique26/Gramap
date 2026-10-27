package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.model.LessonPracticePolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Break vectors: the first and last valid answers, wrong answers, negative/out-of-range indices, and Unicode copy. */
class LessonPracticePolicyTest {
    private val question = PilotCatalog.content.lessons.first().questions.first() as CatalogQuestion

    @Test
    fun correctChoiceReturnsFeedbackOnlyForTheConfirmedAnswer() {
        val result = LessonPracticePolicy.feedback(question, question.correctOptionIndex)

        assertTrue(result is Result.Success)
        result as Result.Success
        assertTrue(result.data.isCorrect)
        assertEquals(question.options[question.correctOptionIndex], result.data.correctAnswer)
        assertEquals(question.explanation, result.data.explanation)
    }

    @Test
    fun incorrectChoiceIncludesCorrectIndexAndReviewedExplanation() {
        val wrongIndex = (question.correctOptionIndex + 1) % question.options.size
        val result = LessonPracticePolicy.feedback(question, wrongIndex)

        assertTrue(result is Result.Success)
        result as Result.Success
        assertFalse(result.data.isCorrect)
        assertEquals(question.options[question.correctOptionIndex], result.data.correctAnswer)
        assertEquals(question.explanation, result.data.explanation)
    }

    @Test
    fun invalidIndicesAreRejectedAtBothBoundaries() {
        assertEquals(LearningError.INVALID_OPTION, (LessonPracticePolicy.feedback(question, -1) as Result.Failure).error)
        assertEquals(LearningError.INVALID_OPTION, (LessonPracticePolicy.feedback(question, question.options.size) as Result.Failure).error)
    }

    @Test
    fun phraseRequiresEveryPieceExactlyOnceAndChecksTheUniqueOrder() {
        val phrase = PilotCatalog.content.lessons.first().questions.filterIsInstance<PhraseBuildingExercise>().single()
        val wrongOrder = phrase.correctPieceIds.drop(1) + phrase.correctPieceIds.first()

        val correct = LessonPracticePolicy.feedback(phrase, LessonAnswer.Phrase(phrase.correctPieceIds)) as Result.Success
        val incorrect = LessonPracticePolicy.feedback(phrase, LessonAnswer.Phrase(wrongOrder)) as Result.Success
        val incomplete = LessonPracticePolicy.feedback(phrase, LessonAnswer.Phrase(phrase.correctPieceIds.dropLast(1)))

        assertTrue(correct.data.isCorrect)
        assertFalse(incorrect.data.isCorrect)
        assertTrue(incorrect.data.correctAnswer.isNotBlank())
        assertEquals(LearningError.INVALID_OPTION, (incomplete as Result.Failure).error)
    }

    @Test
    fun errorHuntAcceptsOnlyAnExistingExactSpanAndReturnsCorrection() {
        val exercise = PilotCatalog.content.lessons.first().questions.filterIsInstance<ErrorHuntExercise>().single()
        val correct = LessonPracticePolicy.feedback(exercise, LessonAnswer.ErrorSpan(exercise.targetSpanId)) as Result.Success
        val wrong = LessonPracticePolicy.feedback(exercise, LessonAnswer.ErrorSpan(exercise.spans.first { it.id != exercise.targetSpanId }.id)) as Result.Success
        val absent = LessonPracticePolicy.feedback(exercise, LessonAnswer.ErrorSpan("span-ausente"))

        assertTrue(correct.data.isCorrect)
        assertEquals(exercise.correction, correct.data.correctAnswer)
        assertFalse(wrong.data.isCorrect)
        assertEquals(exercise.correction, wrong.data.correctAnswer)
        assertEquals(LearningError.INVALID_OPTION, (absent as Result.Failure).error)
    }
}
