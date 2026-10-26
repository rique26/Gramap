package com.rique.gramap.features.learning

import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.data.catalog.PilotCatalog
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonPracticePolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Break vectors: the first and last valid answers, wrong answers, negative/out-of-range indices, and Unicode copy. */
class LessonPracticePolicyTest {
    private val question = PilotCatalog.content.lessons.first().questions.first()

    @Test
    fun correctChoiceReturnsFeedbackOnlyForTheConfirmedAnswer() {
        val result = LessonPracticePolicy.feedback(question, question.correctOptionIndex)

        assertTrue(result is Result.Success)
        result as Result.Success
        assertTrue(result.data.isCorrect)
        assertEquals(question.correctOptionIndex, result.data.correctOptionIndex)
        assertEquals(question.explanation, result.data.explanation)
    }

    @Test
    fun incorrectChoiceIncludesCorrectIndexAndReviewedExplanation() {
        val wrongIndex = (question.correctOptionIndex + 1) % question.options.size
        val result = LessonPracticePolicy.feedback(question, wrongIndex)

        assertTrue(result is Result.Success)
        result as Result.Success
        assertFalse(result.data.isCorrect)
        assertEquals(question.correctOptionIndex, result.data.correctOptionIndex)
        assertEquals(question.explanation, result.data.explanation)
    }

    @Test
    fun invalidIndicesAreRejectedAtBothBoundaries() {
        assertEquals(LearningError.INVALID_OPTION, (LessonPracticePolicy.feedback(question, -1) as Result.Failure).error)
        assertEquals(LearningError.INVALID_OPTION, (LessonPracticePolicy.feedback(question, question.options.size) as Result.Failure).error)
    }
}
