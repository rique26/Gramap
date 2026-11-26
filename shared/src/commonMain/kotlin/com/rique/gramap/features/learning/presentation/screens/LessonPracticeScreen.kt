package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.key
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.core.designsystem.components.GramapButton
import com.rique.gramap.core.designsystem.components.GramapTopBar
import com.rique.gramap.core.designsystem.theme.GramapTheme
import com.rique.gramap.features.learning.presentation.components.ExerciseAnswer
import com.rique.gramap.features.learning.presentation.components.ExerciseFeedback
import com.rique.gramap.features.learning.presentation.components.ExerciseProgress
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonIntroduction
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeState
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.review_queue_title
import gramap.shared.generated.resources.lesson_show_introduction
import gramap.shared.generated.resources.lesson_start_practice
import gramap.shared.generated.resources.lesson_theory_heading
import gramap.shared.generated.resources.lesson_example_heading
import gramap.shared.generated.resources.action_back_to_phases
import gramap.shared.generated.resources.action_confirm_answer
import gramap.shared.generated.resources.action_next_question
import gramap.shared.generated.resources.action_retry_lesson
import gramap.shared.generated.resources.action_show_result
import gramap.shared.generated.resources.error_answers_incomplete
import gramap.shared.generated.resources.error_invalid_answer
import gramap.shared.generated.resources.error_lesson_locked
import gramap.shared.generated.resources.error_lesson_unavailable
import gramap.shared.generated.resources.error_profile_required
import gramap.shared.generated.resources.error_storage
import gramap.shared.generated.resources.exercise_build_phrase
import gramap.shared.generated.resources.exercise_your_phrase
import gramap.shared.generated.resources.lesson_result_errors
import gramap.shared.generated.resources.lesson_result_score
import gramap.shared.generated.resources.lesson_result_title
import gramap.shared.generated.resources.lesson_result_xp
import gramap.shared.generated.resources.lesson_result_xp_total
import gramap.shared.generated.resources.lesson_review_topic_count
import gramap.shared.generated.resources.lesson_review_topics
import gramap.shared.generated.resources.lesson_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LessonPracticeRoot(
    lessonId: String,
    onBack: () -> Unit,
    onOpenReview: () -> Unit,
    viewModel: LessonPracticeViewModel = koinViewModel(parameters = { parametersOf(lessonId) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LessonPracticeScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        onOpenReview = onOpenReview,
    )
}

@Composable
fun LessonPracticeScreen(
    state: LessonPracticeState,
    onAction: (LessonPracticeAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenReview: (() -> Unit)? = null,
) {
    val title = state.session?.lesson?.title ?: stringResource(Res.string.lesson_title)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            GramapTopBar(title, onBack, backDescription = stringResource(Res.string.action_back_to_phases))
        },
    ) { padding ->
        when {
            state.isLoading && state.session == null -> Column(
                Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) { CircularProgressIndicator() }

            state.result != null -> LessonResultContent(
                result = state.result,
                onBack = onBack,
                onRetry = { onAction(LessonPracticeAction.RetryLesson) },
                onOpenReview = onOpenReview,
                modifier = Modifier.fillMaxSize().padding(padding),
            )

            state.showingIntroduction && state.session?.lesson?.introduction != null -> LessonIntroductionContent(
                introduction = state.session.lesson.introduction,
                onOpenPractice = { onAction(LessonPracticeAction.ShowPractice) },
                modifier = Modifier.fillMaxSize().padding(padding),
            )

            state.session != null -> LessonQuestionContent(
                session = state.session,
                questionIndex = state.questionIndex,
                selectedAnswer = state.selectedAnswer,
                feedback = state.feedback,
                isLoading = state.isLoading,
                error = state.error,
                onAction = onAction,
                modifier = Modifier.fillMaxSize().padding(padding),
            )

            else -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(lessonErrorText(state.error ?: LearningError.STORAGE_FAILURE), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onBack) { Text(stringResource(Res.string.action_back_to_phases)) }
            }
        }
    }
}

@Composable
private fun LessonIntroductionContent(
    introduction: LessonIntroduction,
    onOpenPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                stringResource(Res.string.lesson_theory_heading),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
        }
        item { Text(introduction.objectiveAndTheory, style = MaterialTheme.typography.bodyLarge) }
        item {
            Text(
                stringResource(Res.string.lesson_example_heading),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
        }
        item { Text(introduction.example, style = MaterialTheme.typography.bodyLarge) }
        item {
            GramapButton(
                onClick = onOpenPractice,
                label = stringResource(Res.string.lesson_start_practice),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LessonQuestionContent(
    session: LessonSession,
    questionIndex: Int,
    selectedAnswer: LessonAnswer?,
    feedback: LessonAnswerFeedback?,
    isLoading: Boolean,
    error: LearningError?,
    onAction: (LessonPracticeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = session.lesson.questions.getOrNull(questionIndex)
    if (question == null) {
        Column(modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(lessonErrorText(error ?: LearningError.ANSWERS_INCOMPLETE), color = MaterialTheme.colorScheme.error)
            Button(onClick = { onAction(LessonPracticeAction.Continue) }) {
                Text(stringResource(Res.string.action_show_result))
            }
        }
        return
    }

    val listState = key(questionIndex) { rememberLazyListState() }
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ExerciseProgress(questionIndex + 1, session.lesson.questions.size) }
        if (session.lesson.introduction != null) {
            item {
                TextButton(
                    onClick = { onAction(LessonPracticeAction.ShowIntroduction) },
                    enabled = !isLoading,
                ) {
                    Text(stringResource(Res.string.lesson_show_introduction))
                }
            }
        }
        item {
            Text(
                session.topicNames[question.topicId].orEmpty(),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        item { Text(question.prompt, style = MaterialTheme.typography.headlineSmall) }
        when (question) {
            is CatalogQuestion -> items(question.options.indices.toList()) { optionIndex ->
                ExerciseAnswer(
                    text = question.options[optionIndex], index = optionIndex,
                    isSelected = (selectedAnswer as? LessonAnswer.Choice)?.optionIndex == optionIndex,
                    isEnabled = feedback == null && !isLoading,
                    isCorrectAnswer = feedback != null && optionIndex == question.correctOptionIndex,
                    isSelectedWrongAnswer = (selectedAnswer as? LessonAnswer.Choice)?.optionIndex == optionIndex && feedback?.isCorrect == false,
                    onSelect = { onAction(LessonPracticeAction.SelectOption(optionIndex)) },
                )
            }
            is PhraseBuildingExercise -> {
                item { Text(stringResource(Res.string.exercise_build_phrase), style = MaterialTheme.typography.bodyMedium) }
                items(question.pieces) { piece ->
                    val answer = selectedAnswer as? LessonAnswer.Phrase
                    val selected = piece.id in answer?.pieceIds.orEmpty()
                    ExerciseAnswer(
                        text = piece.text, index = question.pieces.indexOf(piece),
                        isSelected = selected, isEnabled = feedback == null && !isLoading,
                        isCorrectAnswer = feedback?.isCorrect == true && piece.id in question.correctPieceIds,
                        isSelectedWrongAnswer = selected && feedback?.isCorrect == false,
                        controlRole = Role.Button,
                        onSelect = { onAction(LessonPracticeAction.TogglePhrasePiece(piece.id)) },
                    )
                }
                item { Text(stringResource(Res.string.exercise_your_phrase, answerText(question, selectedAnswer)), style = MaterialTheme.typography.titleMedium) }
            }
            is ErrorHuntExercise -> items(question.spans) { span ->
                ExerciseAnswer(
                    text = span.text, index = question.spans.indexOf(span),
                    isSelected = (selectedAnswer as? LessonAnswer.ErrorSpan)?.spanId == span.id,
                    isEnabled = feedback == null && !isLoading,
                    isCorrectAnswer = feedback != null && span.id == question.targetSpanId,
                    isSelectedWrongAnswer = (selectedAnswer as? LessonAnswer.ErrorSpan)?.spanId == span.id && feedback?.isCorrect == false,
                    onSelect = { onAction(LessonPracticeAction.SelectErrorSpan(span.id)) },
                )
            }
        }
        if (feedback != null) {
            item {
                ExerciseFeedback(feedback.isCorrect, feedback.correctAnswer, feedback.explanation)
            }
        }
        if (error != null) {
            item { Text(lessonErrorText(error), color = MaterialTheme.colorScheme.error) }
        }
        item {
            val isLastQuestion = questionIndex == session.lesson.questions.lastIndex
            GramapButton(
                onClick = {
                    onAction(if (feedback == null) LessonPracticeAction.ConfirmAnswer else LessonPracticeAction.Continue)
                },
                enabled = if (feedback == null) canConfirm(question, selectedAnswer) && !isLoading else !isLoading,
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(
                    when {
                        feedback == null -> Res.string.action_confirm_answer
                        isLastQuestion -> Res.string.action_show_result
                        else -> Res.string.action_next_question
                    },
                ),
            )
        }
    }
}

private fun canConfirm(question: com.rique.gramap.features.learning.domain.model.LessonExercise, answer: LessonAnswer?): Boolean = when (question) {
    is CatalogQuestion -> (answer as? LessonAnswer.Choice)?.optionIndex?.let { it in question.options.indices } ?: false
    is PhraseBuildingExercise -> (answer as? LessonAnswer.Phrase)?.pieceIds?.size == question.pieces.size
    is ErrorHuntExercise -> (answer as? LessonAnswer.ErrorSpan)?.spanId?.let { id -> question.spans.any { it.id == id } } ?: false
}

private fun answerText(question: PhraseBuildingExercise, answer: LessonAnswer?): String =
    (answer as? LessonAnswer.Phrase)?.pieceIds.orEmpty().mapNotNull { id -> question.pieces.firstOrNull { it.id == id }?.text }.joinToString(" ")

@Composable
private fun LessonResultContent(
    result: LessonResult,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenReview: (() -> Unit)? = null,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.padding(16.dp).size(40.dp))
                }
                Text(
                    stringResource(Res.string.lesson_result_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(Res.string.lesson_result_score, result.correctAnswers, result.totalQuestions),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ResultMetric(
                    stringResource(Res.string.lesson_result_xp, result.xpAwarded),
                    modifier = Modifier.weight(1f),
                )
                ResultMetric(
                    stringResource(Res.string.lesson_result_errors, result.incorrectAnswers),
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Text(
                stringResource(Res.string.lesson_result_xp_total, result.xpTotal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (result.errorsByTopic.isNotEmpty()) {
            item {
                OutlinedCard(
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(Res.string.lesson_review_topics),
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        result.errorsByTopic.forEach { topic ->
                            Text(stringResource(Res.string.lesson_review_topic_count, topic.topicName, topic.occurrenceCount))
                        }
                    }
                }
            }
            if (onOpenReview != null) {
                item {
                    OutlinedButton(onClick = onOpenReview, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.review_queue_title))
                    }
                }
            }
        }
        item {
            GramapButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Res.string.action_back_to_phases),
            )
            TextButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.action_retry_lesson))
            }
        }
    }
}

@Composable
private fun ResultMetric(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(label, Modifier.padding(12.dp), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Preview(name = "Resultado", widthDp = 360, heightDp = 640)
@Composable
private fun LessonResultPreview() {
    GramapTheme {
        ResultMetric(stringResource(Res.string.lesson_result_xp, 40))
    }
}

@Composable
private fun lessonErrorText(error: LearningError): String = stringResource(
    when (error) {
        LearningError.PROFILE_NOT_STARTED -> Res.string.error_profile_required
        LearningError.UNKNOWN_LESSON,
        LearningError.LESSON_NOT_IN_PROGRESS,
        LearningError.UNKNOWN_TOPIC,
        LearningError.REVIEW_ITEM_UNAVAILABLE -> Res.string.error_lesson_unavailable
        LearningError.LESSON_LOCKED, LearningError.ANOTHER_LESSON_IN_PROGRESS -> Res.string.error_lesson_locked
        LearningError.INVALID_OPTION -> Res.string.error_invalid_answer
        LearningError.ANSWERS_INCOMPLETE -> Res.string.error_answers_incomplete
        LearningError.STORAGE_FAILURE -> Res.string.error_storage
    },
)
