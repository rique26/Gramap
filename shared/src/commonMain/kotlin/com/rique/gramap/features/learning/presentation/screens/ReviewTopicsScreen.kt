package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.core.designsystem.components.GramapTopBar
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsAction
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsState
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_open_review
import gramap.shared.generated.resources.action_retry
import gramap.shared.generated.resources.review_queue_title
import gramap.shared.generated.resources.review_topics_empty
import gramap.shared.generated.resources.review_topics_heading
import gramap.shared.generated.resources.review_topics_no_match
import gramap.shared.generated.resources.review_topics_search
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReviewTopicsRoot(
    onBack: () -> Unit,
    onOpenScheduledReviews: () -> Unit,
    onSelectTopic: (String) -> Unit,
    viewModel: ReviewTopicsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReviewTopicsScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        onOpenScheduledReviews = onOpenScheduledReviews,
        onSelectTopic = onSelectTopic,
    )
}

@Composable
internal fun ReviewTopicsScreen(
    state: ReviewTopicsState,
    onAction: (ReviewTopicsAction) -> Unit,
    onBack: () -> Unit,
    onOpenScheduledReviews: () -> Unit,
    onSelectTopic: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = { GramapTopBar(stringResource(Res.string.action_open_review), onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedButton(onClick = onOpenScheduledReviews, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.review_queue_title))
                }
            }
            item {
                Text(
                    stringResource(Res.string.review_topics_heading),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                OutlinedTextField(
                    value = state.query,
                    onValueChange = { onAction(ReviewTopicsAction.QueryChanged(it)) },
                    label = { Text(stringResource(Res.string.review_topics_search)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            when {
                state.isLoading -> item { CircularProgressIndicator() }
                state.error != null -> item {
                    Text(reviewErrorText(state.error), color = MaterialTheme.colorScheme.error)
                    Button(onClick = { onAction(ReviewTopicsAction.RetryLoad) }) {
                        Text(stringResource(Res.string.action_retry))
                    }
                }
                else -> {
                    val topics = state.matchingTopics
                    if (topics.isEmpty()) {
                        item {
                            val message = if (state.topics.isEmpty()) Res.string.review_topics_empty
                            else Res.string.review_topics_no_match
                            Text(stringResource(message))
                        }
                    }
                    items(topics, key = { it.id }) { topic ->
                        OutlinedButton(
                            onClick = { onSelectTopic(topic.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(topic.name)
                        }
                    }
                }
            }
        }
    }
}
