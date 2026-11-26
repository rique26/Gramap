package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.key
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.core.designsystem.components.GramapButton
import com.rique.gramap.core.designsystem.components.GramapTopBar
import com.rique.gramap.features.learning.presentation.components.ExerciseAnswer
import com.rique.gramap.features.learning.presentation.components.ExerciseFeedback
import com.rique.gramap.features.learning.presentation.components.ExerciseProgress
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewSessionItemUi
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
import gramap.shared.generated.resources.action_back_to_review_topics
import gramap.shared.generated.resources.action_back_to_scheduled_reviews
import gramap.shared.generated.resources.review_topic_session_complete
import gramap.shared.generated.resources.review_due_count
import gramap.shared.generated.resources.review_empty
import gramap.shared.generated.resources.review_back_to_catalog
import gramap.shared.generated.resources.review_empty_session
import gramap.shared.generated.resources.review_item_due
import gramap.shared.generated.resources.review_queue_title
import gramap.shared.generated.resources.review_next_due
import gramap.shared.generated.resources.review_session_complete
import gramap.shared.generated.resources.review_session_limit
import gramap.shared.generated.resources.review_session_title
import gramap.shared.generated.resources.review_topic_label
import gramap.shared.generated.resources.error_storage
import gramap.shared.generated.resources.error_lesson_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SpacedReviewQueueRoot(
    onBack: () -> Unit,
    onStartSession: () -> Unit,
    viewModel: SpacedReviewQueueViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(SpacedReviewQueueAction.Refresh)
    }
    SpacedReviewQueueScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        onStartSession = onStartSession,
    )
}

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
        topBar = { GramapTopBar(stringResource(Res.string.review_queue_title), onBack) },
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
                    state.nextDueDate?.let { date ->
                        stringResource(Res.string.review_next_due, date.day, date.month.ordinal + 1, date.year)
                    } ?: stringResource(Res.string.review_empty),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                stringResource(Res.string.review_due_count, state.dueCount),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                stringResource(Res.string.review_session_limit),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            GramapButton(
                                onClick = onStartSession,
                                modifier = Modifier.fillMaxWidth(),
                                label = stringResource(Res.string.action_open_review_session),
                            )
                        }
                    }
                }
                items(state.items, key = SpacedReviewItemUi::id) { item -> ReviewQueueCard(item) }
            }
        }
    }
}

@Composable
private fun ReviewQueueCard(item: SpacedReviewItemUi, modifier: Modifier = Modifier) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.topicName, style = MaterialTheme.typography.titleMedium)
            Text(item.prompt, style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(Res.string.review_item_due),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
fun SpacedReviewSessionRoot(
    topicId: String?,
    onBack: () -> Unit,
    viewModel: SpacedReviewSessionViewModel = koinViewModel { parametersOf(topicId) },
    fromCatalog: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SpacedReviewSessionScreen(state = state, onAction = viewModel::onAction, onBack = onBack, fromCatalog = fromCatalog)
}

@Composable
fun SpacedReviewSessionScreen(
    state: SpacedReviewSessionState,
    onAction: (SpacedReviewSessionAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    fromCatalog: Boolean = false,
) {
    val scheduledBackLabel = if (fromCatalog) Res.string.review_back_to_catalog else Res.string.action_back_to_scheduled_reviews
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { GramapTopBar(state.topicName ?: stringResource(Res.string.review_session_title), onBack) },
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
                backLabel = stringResource(scheduledBackLabel),
                padding = padding,
                onBack = onBack,
            )

            state.isComplete -> CenteredReviewMessage(
                message = if (state.topicName == null) {
                    stringResource(Res.string.review_session_complete, state.items.size)
                } else {
                    stringResource(Res.string.review_topic_session_complete, state.correctCount, state.items.size)
                },
                backLabel = stringResource(
                    if (state.topicName == null) scheduledBackLabel
                    else Res.string.action_back_to_review_topics,
                ),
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
    questionItem: ReviewSessionItemUi,
    onAction: (SpacedReviewSessionAction) -> Unit,
    padding: PaddingValues,
) {
    val listState = key(state.questionIndex) { rememberLazyListState() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ExerciseProgress(state.questionIndex + 1, state.items.size)
        }
        item {
            Text(
                stringResource(Res.string.review_topic_label, questionItem.topicName),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(questionItem.prompt, style = MaterialTheme.typography.headlineSmall)
        }
        items(questionItem.options.indices.toList()) { index ->
            ExerciseAnswer(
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
            item {
                ExerciseFeedback(
                    isCorrect = feedback.isCorrect,
                    correctAnswer = questionItem.options.getOrNull(feedback.correctOptionIndex).orEmpty(),
                    explanation = feedback.explanation,
                )
            }
        }
        item {
            val hasFeedback = state.feedback != null
            GramapButton(
                onClick = {
                    onAction(if (hasFeedback) SpacedReviewSessionAction.Continue else SpacedReviewSessionAction.ConfirmAnswer)
                },
                enabled = !state.isSubmitting && (hasFeedback || state.selectedOptionIndex != null),
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(
                    when {
                        !hasFeedback -> Res.string.action_confirm_answer
                        state.questionIndex == state.items.lastIndex -> Res.string.action_finish_review_session
                        else -> Res.string.action_next_review_question
                    },
                ),
            )
        }
    }
}

@Composable
private fun CenteredReviewMessage(
    message: String,
    backLabel: String,
    padding: PaddingValues,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.titleLarge)
        Button(onClick = onBack) { Text(backLabel) }
    }
}

@Composable
internal fun reviewErrorText(error: LearningError): String = stringResource(
    when (error) {
        LearningError.STORAGE_FAILURE -> Res.string.error_storage
        else -> Res.string.error_lesson_unavailable
    },
)
