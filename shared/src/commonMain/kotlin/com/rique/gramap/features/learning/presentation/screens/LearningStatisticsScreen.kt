package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedCard
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.core.designsystem.components.GramapTopBar
import com.rique.gramap.core.designsystem.theme.GramapTheme
import com.rique.gramap.features.learning.domain.model.LearningStatistics
import com.rique.gramap.features.learning.domain.model.TopicErrorSummary
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsState
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_retry
import gramap.shared.generated.resources.statistics_completed_lessons
import gramap.shared.generated.resources.statistics_completion
import gramap.shared.generated.resources.statistics_empty_errors
import gramap.shared.generated.resources.statistics_error_count
import gramap.shared.generated.resources.statistics_error_title
import gramap.shared.generated.resources.statistics_loading_error
import gramap.shared.generated.resources.statistics_progress_accessibility
import gramap.shared.generated.resources.statistics_progress_title
import gramap.shared.generated.resources.statistics_pilot_history
import gramap.shared.generated.resources.statistics_title
import gramap.shared.generated.resources.statistics_xp_total
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LearningStatisticsRoot(
    onBack: () -> Unit,
    viewModel: LearningStatisticsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LearningStatisticsScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
}

@Composable
fun LearningStatisticsScreen(
    state: LearningStatisticsState,
    onAction: (LearningStatisticsAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { GramapTopBar(stringResource(Res.string.statistics_title), onBack) },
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
                Text(stringResource(Res.string.statistics_loading_error), color = MaterialTheme.colorScheme.error)
                Button(onClick = { onAction(LearningStatisticsAction.RetryLoad) }) {
                    Text(stringResource(Res.string.action_retry))
                }
            }

            state.statistics != null -> StatisticsContent(
                statistics = state.statistics,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        }
    }
}

@Composable
private fun StatisticsContent(
    statistics: LearningStatistics,
    modifier: Modifier = Modifier,
) {
    val progress = if (statistics.totalLessons <= 0) 0f
    else (statistics.completedLessons.toFloat() / statistics.totalLessons).coerceIn(0f, 1f)
    val largestErrorCount = statistics.topicsWithErrors.maxOfOrNull { it.occurrenceCount }?.coerceAtLeast(1) ?: 1
    val progressDescription = stringResource(
        Res.string.statistics_progress_accessibility,
        statistics.completedLessons,
        statistics.totalLessons,
    )

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(56.dp).clearAndSetSemantics {},
                        strokeWidth = 6.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(Res.string.statistics_progress_title),
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            stringResource(Res.string.statistics_completion, "${statistics.completionPercent}%"),
                            modifier = Modifier.semantics {
                                progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                                contentDescription = progressDescription
                            },
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            stringResource(
                                Res.string.statistics_completed_lessons,
                                statistics.completedLessons,
                                statistics.totalLessons,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Text(
                    stringResource(Res.string.statistics_xp_total, statistics.xpTotal),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        if (statistics.pilotHistory.isNotEmpty()) {
            item {
                Text(
                    stringResource(Res.string.statistics_pilot_history),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            items(statistics.pilotHistory) { title ->
                Text(title, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(Res.string.statistics_error_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
        }
        if (statistics.topicsWithErrors.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Text(
                        stringResource(Res.string.statistics_empty_errors),
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        } else {
            items(statistics.topicsWithErrors, key = TopicErrorSummary::topicId) { topic ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(topic.topicName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(Res.string.statistics_error_count, topic.occurrenceCount),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        LinearProgressIndicator(
                            progress = { (topic.occurrenceCount.toFloat() / largestErrorCount).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                            color = MaterialTheme.colorScheme.error,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Estatísticas · compacto", widthDp = 360, heightDp = 640)
@Composable
private fun LearningStatisticsCompactPreview() {
    GramapTheme {
        LearningStatisticsScreen(
            state = previewStatisticsState(),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview(name = "Estatísticas · amplo", widthDp = 600, heightDp = 840)
@Composable
private fun LearningStatisticsWidePreview() {
    GramapTheme {
        LearningStatisticsScreen(
            state = previewStatisticsState(),
            onAction = {},
            onBack = {},
        )
    }
}

private fun previewStatisticsState() = LearningStatisticsState(
    isLoading = false,
    statistics = LearningStatistics(
        completedLessons = 1,
        totalLessons = 3,
        xpTotal = 30,
        topicsWithErrors = listOf(
            TopicErrorSummary("acentuacao", "Acentuação gráfica", 4),
            TopicErrorSummary("crase", "Crase", 2),
        ),
    ),
)
