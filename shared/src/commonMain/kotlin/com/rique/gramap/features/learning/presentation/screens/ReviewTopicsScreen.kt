package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.core.designsystem.components.GramapButton
import com.rique.gramap.core.designsystem.components.GramapTopBar
import com.rique.gramap.core.designsystem.theme.GramapTheme
import com.rique.gramap.features.learning.presentation.model.ReviewCategory
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicUi
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsAction
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsState
import com.rique.gramap.features.learning.presentation.viewmodel.ReviewTopicsViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueAction
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueState
import com.rique.gramap.features.learning.presentation.viewmodel.SpacedReviewQueueViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_open_review
import gramap.shared.generated.resources.action_retry
import gramap.shared.generated.resources.review_category_agreement
import gramap.shared.generated.resources.review_category_collapsed
import gramap.shared.generated.resources.review_category_expanded
import gramap.shared.generated.resources.review_category_other
import gramap.shared.generated.resources.review_category_punctuation
import gramap.shared.generated.resources.review_category_spelling
import gramap.shared.generated.resources.review_category_syntax
import gramap.shared.generated.resources.review_category_topics
import gramap.shared.generated.resources.review_category_word_classes
import gramap.shared.generated.resources.review_category_writing
import gramap.shared.generated.resources.review_clear_search
import gramap.shared.generated.resources.review_next_due
import gramap.shared.generated.resources.review_open_queue
import gramap.shared.generated.resources.review_pending_questions
import gramap.shared.generated.resources.review_queue_title
import gramap.shared.generated.resources.review_start_today
import gramap.shared.generated.resources.review_today_clear
import gramap.shared.generated.resources.review_today_unavailable
import gramap.shared.generated.resources.review_topics_empty
import gramap.shared.generated.resources.review_topics_heading
import gramap.shared.generated.resources.review_topics_no_match
import gramap.shared.generated.resources.review_topics_search
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ReviewTopicsRoot(
    onBack: () -> Unit,
    onOpenScheduledReviews: () -> Unit,
    onStartScheduledReview: () -> Unit,
    onSelectTopic: (String) -> Unit,
    viewModel: ReviewTopicsViewModel = koinViewModel(),
    queueViewModel: SpacedReviewQueueViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val queue by queueViewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        queueViewModel.onAction(SpacedReviewQueueAction.Refresh)
    }
    ReviewTopicsScreen(
        state = state,
        queue = queue,
        onAction = viewModel::onAction,
        onBack = onBack,
        onOpenScheduledReviews = onOpenScheduledReviews,
        onStartScheduledReview = onStartScheduledReview,
        onSelectTopic = onSelectTopic,
    )
}

@Composable
internal fun ReviewTopicsScreen(
    state: ReviewTopicsState,
    queue: SpacedReviewQueueState,
    onAction: (ReviewTopicsAction) -> Unit,
    onBack: () -> Unit,
    onOpenScheduledReviews: () -> Unit,
    onStartScheduledReview: () -> Unit,
    onSelectTopic: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupedTopics = remember(state.topics) { state.topics.groupBy { it.category } }
    val focusManager = LocalFocusManager.current
    val openTopic: (String) -> Unit = { topicId ->
        focusManager.clearFocus()
        onSelectTopic(topicId)
    }

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = { GramapTopBar(stringResource(Res.string.action_open_review), onBack) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "today") {
                    TodayReviewCard(
                        dueCount = queue.dueCount.takeUnless { queue.isLoading || queue.error != null },
                        nextDueDate = queue.nextDueDate,
                        hasError = queue.error != null,
                        onOpenQueue = onOpenScheduledReviews,
                        onStart = onStartScheduledReview,
                    )
                }
                item(key = "search") {
                    ReviewSearch(
                        query = state.query,
                        onQueryChanged = { onAction(ReviewTopicsAction.QueryChanged(it)) },
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                when {
                    state.isLoading -> item { CircularProgressIndicator(Modifier.padding(12.dp)) }
                    state.error != null -> item {
                        Text(reviewErrorText(state.error), color = MaterialTheme.colorScheme.error)
                        Button(onClick = { onAction(ReviewTopicsAction.RetryLoad) }) {
                            Text(stringResource(Res.string.action_retry))
                        }
                    }
                    state.topics.isEmpty() -> item {
                        Text(stringResource(Res.string.review_topics_empty))
                    }
                    state.isSearching -> {
                        val matches = state.matchingTopics
                        if (matches.isEmpty()) item { Text(stringResource(Res.string.review_topics_no_match)) }
                        items(matches, key = { "topic-${it.id}" }) { topic ->
                            OutlinedCard(
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                ),
                            ) {
                                ReviewTopicRow(topic, onClick = { openTopic(topic.id) }, showCategory = true)
                            }
                        }
                    }
                    else -> items(ReviewCategory.entries.filter { it in groupedTopics }, key = { "category-${it.name}" }) { category ->
                        CategoryCard(
                            category = category,
                            topics = groupedTopics.getValue(category),
                            expanded = state.expandedCategory == category,
                            onToggle = { onAction(ReviewTopicsAction.ToggleCategory(category)) },
                            onSelectTopic = openTopic,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewSearch(query: String, onQueryChanged: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(Res.string.review_topics_heading),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            label = { Text(stringResource(Res.string.review_topics_search)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isEmpty()) null else {
                {
                    IconButton(onClick = { onQueryChanged("") }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.review_clear_search))
                    }
                }
            },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TodayReviewCard(
    dueCount: Int?,
    nextDueDate: LocalDate?,
    hasError: Boolean,
    onOpenQueue: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val hasPending = dueCount != null && dueCount > 0
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLowest, contentColor = colors.primary) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.EventAvailable, contentDescription = null)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        stringResource(Res.string.review_queue_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    when {
                        hasError -> Text(stringResource(Res.string.review_today_unavailable))
                        dueCount == null -> CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        dueCount > 0 -> Text(pluralStringResource(Res.plurals.review_pending_questions, dueCount, dueCount))
                        nextDueDate != null -> Text(
                            stringResource(
                                Res.string.review_next_due,
                                nextDueDate.day, nextDueDate.month.ordinal + 1, nextDueDate.year,
                            ),
                        )
                        else -> Text(stringResource(Res.string.review_today_clear))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hasPending) {
                    GramapButton(onClick = onStart, label = stringResource(Res.string.review_start_today), modifier = Modifier.weight(1f))
                }
                TextButton(onClick = onOpenQueue, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(Res.string.review_open_queue))
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: ReviewCategory,
    topics: List<ReviewTopicUi>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelectTopic: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val state = stringResource(if (expanded) Res.string.review_category_expanded else Res.string.review_category_collapsed)
    OutlinedCard(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surfaceContainerLowest),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onToggle)
                .semantics { stateDescription = state }.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val tileColor = when (category) {
                ReviewCategory.SPELLING, ReviewCategory.PUNCTUATION -> colors.primaryContainer to colors.onPrimaryContainer
                ReviewCategory.WORD_CLASSES, ReviewCategory.AGREEMENT_AND_GOVERNMENT -> colors.secondaryContainer to colors.onSecondaryContainer
                else -> colors.tertiaryContainer to colors.onTertiaryContainer
            }
            Surface(shape = MaterialTheme.shapes.small, color = tileColor.first, contentColor = tileColor.second) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Icon(category.icon, contentDescription = null)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(category.title), style = MaterialTheme.typography.titleMedium)
                Text(
                    pluralStringResource(Res.plurals.review_category_topics, topics.size, topics.size),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
        if (expanded) {
            for (topic in topics) {
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colors.outlineVariant)
                ReviewTopicRow(topic, onClick = { onSelectTopic(topic.id) })
            }
        }
    }
}

@Composable
private fun ReviewTopicRow(
    topic: ReviewTopicUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCategory: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(topic.name, style = MaterialTheme.typography.titleSmall)
            if (showCategory) {
                Text(
                    stringResource(topic.category.title),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}

private val ReviewCategory.title
    get() = when (this) {
        ReviewCategory.SPELLING -> Res.string.review_category_spelling
        ReviewCategory.WORD_CLASSES -> Res.string.review_category_word_classes
        ReviewCategory.SYNTAX -> Res.string.review_category_syntax
        ReviewCategory.AGREEMENT_AND_GOVERNMENT -> Res.string.review_category_agreement
        ReviewCategory.PUNCTUATION -> Res.string.review_category_punctuation
        ReviewCategory.TEXT_AND_WRITING -> Res.string.review_category_writing
        ReviewCategory.OTHER -> Res.string.review_category_other
    }

private val ReviewCategory.icon
    get() = when (this) {
        ReviewCategory.SPELLING -> Icons.Filled.Spellcheck
        ReviewCategory.WORD_CLASSES -> Icons.Filled.TextFields
        ReviewCategory.SYNTAX -> Icons.Filled.AccountTree
        ReviewCategory.AGREEMENT_AND_GOVERNMENT -> Icons.AutoMirrored.Filled.Rule
        ReviewCategory.PUNCTUATION -> Icons.Filled.FormatQuote
        ReviewCategory.TEXT_AND_WRITING -> Icons.Filled.Create
        ReviewCategory.OTHER -> Icons.AutoMirrored.Filled.LibraryBooks
    }

@Preview
@Composable
private fun ReviewTopicsCatalogPreview() {
    GramapTheme {
        ReviewTopicsScreen(
            state = ReviewTopicsState(
                isLoading = false,
                topics = listOf(
                    ReviewTopicUi("acentuacao", "Acentuação", ReviewCategory.SPELLING),
                    ReviewTopicUi("crase", "Crase", ReviewCategory.AGREEMENT_AND_GOVERNMENT),
                    ReviewTopicUi("engenharia-regencia", "Regência", ReviewCategory.AGREEMENT_AND_GOVERNMENT),
                ),
                expandedCategory = ReviewCategory.AGREEMENT_AND_GOVERNMENT,
            ),
            queue = SpacedReviewQueueState(isLoading = false, nextDueDate = LocalDate(2026, 11, 27)),
            onAction = {},
            onBack = {},
            onOpenScheduledReviews = {},
            onStartScheduledReview = {},
            onSelectTopic = {},
        )
    }
}

@Preview
@Composable
private fun ReviewTopicsSearchPreview() {
    GramapTheme {
        ReviewTopicsScreen(
            state = ReviewTopicsState(
                isLoading = false,
                topics = listOf(ReviewTopicUi("crase", "Crase", ReviewCategory.AGREEMENT_AND_GOVERNMENT)),
                query = "cra",
            ),
            queue = SpacedReviewQueueState(isLoading = false),
            onAction = {},
            onBack = {},
            onOpenScheduledReviews = {},
            onStartScheduledReview = {},
            onSelectTopic = {},
        )
    }
}

@Preview(widthDp = 320)
@Composable
private fun PendingReviewCardPreview() {
    GramapTheme { TodayReviewCard(3, null, false, onOpenQueue = {}, onStart = {}) }
}

@Preview
@Composable
private fun LoadingReviewCardPreview() {
    GramapTheme { TodayReviewCard(null, null, false, onOpenQueue = {}, onStart = {}) }
}

@Preview
@Composable
private fun UnavailableReviewCardPreview() {
    GramapTheme { TodayReviewCard(null, null, true, onOpenQueue = {}, onStart = {}) }
}
