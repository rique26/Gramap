package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.CatalogQuestion
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeState
import com.rique.gramap.features.learning.presentation.viewmodel.LessonPracticeViewModel
import gramap.shared.generated.resources.Res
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
import gramap.shared.generated.resources.feedback_correct
import gramap.shared.generated.resources.feedback_correct_answer
import gramap.shared.generated.resources.feedback_incorrect
import gramap.shared.generated.resources.lesson_result_errors
import gramap.shared.generated.resources.lesson_result_score
import gramap.shared.generated.resources.lesson_result_title
import gramap.shared.generated.resources.lesson_result_xp
import gramap.shared.generated.resources.lesson_result_xp_total
import gramap.shared.generated.resources.lesson_review_topic_count
import gramap.shared.generated.resources.lesson_review_topics
import gramap.shared.generated.resources.question_counter
import gramap.shared.generated.resources.lesson_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LessonPracticeRoot(
    lessonId: String,
    onBack: () -> Unit,
    viewModel: LessonPracticeViewModel = koinViewModel(parameters = { parametersOf(lessonId) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LessonPracticeScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonPracticeScreen(
    state: LessonPracticeState,
    onAction: (LessonPracticeAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = state.session?.lesson?.title ?: stringResource(Res.string.lesson_title)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back_to_phases))
                    }
                },
            )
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

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                stringResource(Res.string.question_counter, questionIndex + 1, session.lesson.questions.size),
                style = MaterialTheme.typography.labelLarge,
            )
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
                AnswerOption(
                    text = question.options[optionIndex], index = optionIndex,
                    isSelected = (selectedAnswer as? LessonAnswer.Choice)?.optionIndex == optionIndex,
                    isEnabled = feedback == null && !isLoading,
                    isCorrectAnswer = feedback != null && optionIndex == question.correctOptionIndex,
                    isSelectedWrongAnswer = (selectedAnswer as? LessonAnswer.Choice)?.optionIndex == optionIndex && feedback?.isCorrect == false,
                    onSelect = { onAction(LessonPracticeAction.SelectOption(optionIndex)) },
                )
            }
            is PhraseBuildingExercise -> {
                item { Text("Toque nas peças para montar a frase. Toque novamente para remover.", style = MaterialTheme.typography.bodyMedium) }
                items(question.pieces) { piece ->
                    val answer = selectedAnswer as? LessonAnswer.Phrase
                    val selected = piece.id in answer?.pieceIds.orEmpty()
                    AnswerOption(
                        text = piece.text, index = question.pieces.indexOf(piece) + 1,
                        isSelected = selected, isEnabled = feedback == null && !isLoading,
                        isCorrectAnswer = feedback?.isCorrect == true && piece.id in question.correctPieceIds,
                        isSelectedWrongAnswer = selected && feedback?.isCorrect == false,
                        controlRole = Role.Button,
                        onSelect = { onAction(LessonPracticeAction.TogglePhrasePiece(piece.id)) },
                    )
                }
                item { Text("Sua frase: ${answerText(question, selectedAnswer)}", style = MaterialTheme.typography.titleMedium) }
            }
            is ErrorHuntExercise -> items(question.spans) { span ->
                AnswerOption(
                    text = span.text, index = question.spans.indexOf(span) + 1,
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
                FeedbackPanel(feedback = feedback, correctAnswer = feedback.correctAnswer)
            }
        }
        if (error != null) {
            item { Text(lessonErrorText(error), color = MaterialTheme.colorScheme.error) }
        }
        item {
            val isLastQuestion = questionIndex == session.lesson.questions.lastIndex
            Button(
                onClick = {
                    onAction(if (feedback == null) LessonPracticeAction.ConfirmAnswer else LessonPracticeAction.Continue)
                },
                enabled = if (feedback == null) canConfirm(question, selectedAnswer) && !isLoading else !isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(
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
}

private fun canConfirm(question: com.rique.gramap.features.learning.domain.model.LessonExercise, answer: LessonAnswer?): Boolean = when (question) {
    is CatalogQuestion -> (answer as? LessonAnswer.Choice)?.optionIndex?.let { it in question.options.indices } ?: false
    is PhraseBuildingExercise -> (answer as? LessonAnswer.Phrase)?.pieceIds?.size == question.pieces.size
    is ErrorHuntExercise -> (answer as? LessonAnswer.ErrorSpan)?.spanId?.let { id -> question.spans.any { it.id == id } } ?: false
}

private fun answerText(question: PhraseBuildingExercise, answer: LessonAnswer?): String =
    (answer as? LessonAnswer.Phrase)?.pieceIds.orEmpty().mapNotNull { id -> question.pieces.firstOrNull { it.id == id }?.text }.joinToString(" ")

@Composable
private fun AnswerOption(
    text: String,
    index: Int,
    isSelected: Boolean,
    isEnabled: Boolean,
    isCorrectAnswer: Boolean,
    isSelectedWrongAnswer: Boolean,
    controlRole: Role = Role.RadioButton,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = when {
        isCorrectAnswer -> MaterialTheme.colorScheme.primaryContainer
        isSelectedWrongAnswer -> MaterialTheme.colorScheme.errorContainer
        isSelected -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    Card(
        onClick = onSelect,
        enabled = isEnabled,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            selected = isSelected
            role = controlRole
            contentDescription = "Alternativa ${index + 1}: $text"
        },
        colors = CardDefaults.cardColors(containerColor = background),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun FeedbackPanel(feedback: LessonAnswerFeedback, correctAnswer: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(if (feedback.isCorrect) Res.string.feedback_correct else Res.string.feedback_incorrect),
            color = if (feedback.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleMedium,
        )
        if (!feedback.isCorrect) {
            Text(stringResource(Res.string.feedback_correct_answer, correctAnswer), style = MaterialTheme.typography.bodyMedium)
        }
        Text(feedback.explanation, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LessonResultContent(
    result: LessonResult,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text(stringResource(Res.string.lesson_result_title), style = MaterialTheme.typography.headlineSmall) }
        item { Text(stringResource(Res.string.lesson_result_score, result.correctAnswers, result.totalQuestions), style = MaterialTheme.typography.titleLarge) }
        item { Text(stringResource(Res.string.lesson_result_errors, result.incorrectAnswers)) }
        item { Text(stringResource(Res.string.lesson_result_xp, result.xpAwarded)) }
        item { Text(stringResource(Res.string.lesson_result_xp_total, result.xpTotal)) }
        if (result.errorsByTopic.isNotEmpty()) {
            item { Text(stringResource(Res.string.lesson_review_topics), style = MaterialTheme.typography.titleMedium) }
            items(result.errorsByTopic) { topic ->
                Text(stringResource(Res.string.lesson_review_topic_count, topic.topicName, topic.occurrenceCount))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.action_back_to_phases))
                }
                Button(onClick = onRetry, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.action_retry_lesson))
                }
            }
        }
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
