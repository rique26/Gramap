package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewFeedbackUi
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewItemUi
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueAction
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueState
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionAction
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionState
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewSessionViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_confirm_answer
import gramap.shared.generated.resources.action_finish_review_session
import gramap.shared.generated.resources.action_next_review_question
import gramap.shared.generated.resources.action_open_review_session
import gramap.shared.generated.resources.action_retry
import gramap.shared.generated.resources.action_return_to_phases
import gramap.shared.generated.resources.feedback_correct
import gramap.shared.generated.resources.feedback_correct_answer
import gramap.shared.generated.resources.feedback_incorrect
import gramap.shared.generated.resources.review_due_count
import gramap.shared.generated.resources.review_empty
import gramap.shared.generated.resources.review_empty_session
import gramap.shared.generated.resources.review_item_due
import gramap.shared.generated.resources.review_question_counter
import gramap.shared.generated.resources.review_queue_title
import gramap.shared.generated.resources.review_session_complete
import gramap.shared.generated.resources.review_session_limit
import gramap.shared.generated.resources.review_session_title
import gramap.shared.generated.resources.review_topic_label
import gramap.shared.generated.resources.error_storage
import gramap.shared.generated.resources.error_lesson_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SpacedReviewQueueRoot(
    onBack: () -> Unit,
    onStartSession: () -> Unit,
    viewModel: SpacedReviewQueueViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SpacedReviewQueueScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        onStartSession = onStartSession,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacedReviewQueueScreen(
    state: SpacedReviewQueueState,
    onAction: (SpacedReviewQueueAction) -> Unit,
    onBack: () -> Unit,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.review_queue_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(Res.string.action_return_to_phases)) } },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            state.error != null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(reviewErrorText(state.error), color = MaterialTheme.colorScheme.error)
                Button(onClick = { onAction(SpacedReviewQueueAction.RetryLoad) }) {
                    Text(stringResource(Res.string.action_retry))
                }
            }

            state.items.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(Res.string.review_empty),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        stringResource(Res.string.review_due_count, state.dueCount),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(Res.string.review_session_limit),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                items(state.items, key = SpacedReviewItemUi::id) { item -> ReviewQueueCard(item) }
                item {
                    Button(onClick = onStartSession, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.action_open_review_session))
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewQueueCard(item: SpacedReviewItemUi, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "${item.topicName}, ${item.prompt}"
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.topicName, style = MaterialTheme.typography.titleMedium)
            Text(item.prompt, style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(Res.string.review_item_due), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun SpacedReviewSessionRoot(
    onBack: () -> Unit,
    viewModel: SpacedReviewSessionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SpacedReviewSessionScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacedReviewSessionScreen(
    state: SpacedReviewSessionState,
    onAction: (SpacedReviewSessionAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.review_session_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(Res.string.action_return_to_phases)) } },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            state.error != null && state.currentItem == null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(reviewErrorText(state.error), color = MaterialTheme.colorScheme.error)
                Button(onClick = { onAction(SpacedReviewSessionAction.RetryLoad) }) {
                    Text(stringResource(Res.string.action_retry))
                }
            }

            state.isComplete && state.items.isEmpty() -> CenteredReviewMessage(
                message = stringResource(Res.string.review_empty_session),
                padding = padding,
                onBack = onBack,
            )

            state.isComplete -> CenteredReviewMessage(
                message = stringResource(Res.string.review_session_complete, state.items.size),
                padding = padding,
                onBack = onBack,
            )

            state.currentItem != null -> ReviewQuestionContent(
                state = state,
                questionItem = requireNotNull(state.currentItem),
                onAction = onAction,
                padding = padding,
            )
        }
    }
}

@Composable
private fun ReviewQuestionContent(
    state: SpacedReviewSessionState,
    questionItem: SpacedReviewItemUi,
    onAction: (SpacedReviewSessionAction) -> Unit,
    padding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                stringResource(Res.string.review_question_counter, state.questionIndex + 1, state.items.size),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                stringResource(Res.string.review_topic_label, questionItem.topicName),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(questionItem.prompt, style = MaterialTheme.typography.headlineSmall)
        }
        items(questionItem.options.indices.toList()) { index ->
            ReviewAnswerOption(
                text = questionItem.options[index],
                index = index,
                isSelected = state.selectedOptionIndex == index,
                isEnabled = state.feedback == null && !state.isSubmitting,
                isCorrectAnswer = state.feedback?.correctOptionIndex == index,
                isSelectedWrongAnswer = state.feedback?.isCorrect == false && state.selectedOptionIndex == index,
                onSelect = { onAction(SpacedReviewSessionAction.SelectOption(index)) },
            )
        }
        if (state.error != null) {
            item { Text(reviewErrorText(state.error), color = MaterialTheme.colorScheme.error) }
        }
        state.feedback?.let { feedback ->
            item { ReviewFeedback(feedback, questionItem) }
        }
        item {
            if (state.feedback == null) {
                Button(
                    onClick = { onAction(SpacedReviewSessionAction.ConfirmAnswer) },
                    enabled = state.selectedOptionIndex != null && !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.action_confirm_answer))
                }
            } else {
                Button(
                    onClick = { onAction(SpacedReviewSessionAction.Continue) },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (state.questionIndex == state.items.lastIndex) {
                                Res.string.action_finish_review_session
                            } else {
                                Res.string.action_next_review_question
                            },
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewAnswerOption(
    text: String,
    index: Int,
    isSelected: Boolean,
    isEnabled: Boolean,
    isCorrectAnswer: Boolean,
    isSelectedWrongAnswer: Boolean,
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
            role = Role.RadioButton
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
private fun ReviewFeedback(feedback: SpacedReviewFeedbackUi, item: SpacedReviewItemUi) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(if (feedback.isCorrect) Res.string.feedback_correct else Res.string.feedback_incorrect),
            color = if (feedback.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleMedium,
        )
        if (!feedback.isCorrect) {
            Text(
                stringResource(Res.string.feedback_correct_answer, item.options[feedback.correctOptionIndex]),
            )
        }
        Text(feedback.explanation, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CenteredReviewMessage(message: String, padding: PaddingValues, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.titleLarge)
        Button(onClick = onBack) { Text(stringResource(Res.string.action_return_to_phases)) }
    }
}

@Composable
private fun reviewErrorText(error: LearningError): String = stringResource(
    when (error) {
        LearningError.STORAGE_FAILURE -> Res.string.error_storage
        else -> Res.string.error_lesson_unavailable
    },
)
