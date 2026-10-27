package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeState
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.LessonStageUi
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_continue_learning
import gramap.shared.generated.resources.action_open_review
import gramap.shared.generated.resources.action_open_statistics
import gramap.shared.generated.resources.action_text_correction
import gramap.shared.generated.resources.action_save_name
import gramap.shared.generated.resources.action_start_learning
import gramap.shared.generated.resources.app_title
import gramap.shared.generated.resources.display_name_optional
import gramap.shared.generated.resources.error_active_lesson
import gramap.shared.generated.resources.error_generic
import gramap.shared.generated.resources.error_lesson_locked
import gramap.shared.generated.resources.error_lesson_unavailable
import gramap.shared.generated.resources.error_profile_required
import gramap.shared.generated.resources.error_storage
import gramap.shared.generated.resources.onboarding_description
import gramap.shared.generated.resources.onboarding_title
import gramap.shared.generated.resources.pilot_complete
import gramap.shared.generated.resources.pilot_subtitle
import gramap.shared.generated.resources.pilot_title
import gramap.shared.generated.resources.profile_default_name
import gramap.shared.generated.resources.profile_level
import gramap.shared.generated.resources.profile_welcome
import gramap.shared.generated.resources.profile_xp
import gramap.shared.generated.resources.stage_completed
import gramap.shared.generated.resources.stage_current
import gramap.shared.generated.resources.stage_locked
import gramap.shared.generated.resources.stage_question_progress
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LearningHomeRoot(
    onOpenLesson: (String) -> Unit,
    onOpenReview: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenTextCorrection: () -> Unit,
    viewModel: LearningHomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LearningHomeScreen(
        state = state,
        onAction = viewModel::onAction,
        onOpenLesson = onOpenLesson,
        onOpenReview = onOpenReview,
        onOpenStatistics = onOpenStatistics,
        onOpenTextCorrection = onOpenTextCorrection,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningHomeScreen(
    state: LearningHomeState,
    onAction: (LearningHomeAction) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenReview: () -> Unit,
    onOpenTextCorrection: () -> Unit,
    onOpenStatistics: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.app_title)) }) },
    ) { padding ->
        when {
            state.isLoading && !state.isProfileStarted -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            !state.isProfileStarted -> OnboardingPanel(
                displayName = state.displayNameDraft,
                error = state.error,
                onNameChange = { onAction(LearningHomeAction.DisplayNameChanged(it)) },
                onStart = { onAction(LearningHomeAction.StartProfile) },
                modifier = Modifier.fillMaxSize().padding(padding),
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    ProfilePanel(
                        displayName = state.displayName ?: stringResource(Res.string.profile_default_name),
                        displayNameDraft = state.displayNameDraft,
                        level = state.level,
                        xpTotal = state.xpTotal,
                        onNameChange = { onAction(LearningHomeAction.DisplayNameChanged(it)) },
                        onSaveName = { onAction(LearningHomeAction.SaveDisplayName) },
                    )
                }
                item {
                    OutlinedButton(onClick = onOpenReview, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.action_open_review))
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenStatistics, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.action_open_statistics))
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenTextCorrection, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.action_text_correction))
                    }
                }
                item {
                    Column {
                        Text(stringResource(Res.string.pilot_title), style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(Res.string.pilot_subtitle), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                items(state.stages, key = LessonStageUi::id) { stage ->
                    PhaseCard(
                        stage = stage,
                        onClick = {
                            when (stage.availability) {
                                LessonAvailability.LOCKED -> onAction(LearningHomeAction.SelectLockedLesson(stage.id))
                                LessonAvailability.CURRENT, LessonAvailability.COMPLETED -> onOpenLesson(stage.id)
                            }
                        },
                    )
                }
                if (state.continueLessonId != null) {
                    item {
                        Button(
                            onClick = { onOpenLesson(state.continueLessonId) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(Res.string.action_continue_learning)) }
                    }
                } else if (state.stages.isNotEmpty() && state.stages.all { it.availability == LessonAvailability.COMPLETED }) {
                    item { Text(stringResource(Res.string.pilot_complete), style = MaterialTheme.typography.bodyLarge) }
                }
                state.blockedMessage?.let { message ->
                    item {
                        Text(
                            message,
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = message },
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                state.error?.let { error ->
                    item { Text(learningErrorText(error), color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPanel(
    displayName: String,
    error: LearningError?,
    onNameChange: (String) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(stringResource(Res.string.onboarding_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(Res.string.onboarding_description), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = displayName,
            onValueChange = onNameChange,
            label = { Text(stringResource(Res.string.display_name_optional)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.action_start_learning))
        }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(learningErrorText(error), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ProfilePanel(
    displayName: String,
    displayNameDraft: String,
    level: Int,
    xpTotal: Long,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(Res.string.profile_welcome, displayName),
                style = MaterialTheme.typography.titleLarge,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.profile_level, level), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(Res.string.profile_xp, xpTotal), style = MaterialTheme.typography.titleMedium)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = displayNameDraft,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(Res.string.display_name_optional)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onSaveName) { Text(stringResource(Res.string.action_save_name)) }
            }
        }
    }
}

@Composable
private fun PhaseCard(stage: LessonStageUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val statusLabel = stringResource(
        when (stage.availability) {
            LessonAvailability.COMPLETED -> Res.string.stage_completed
            LessonAvailability.CURRENT -> Res.string.stage_current
            LessonAvailability.LOCKED -> Res.string.stage_locked
        },
    )
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "${stage.title}, $statusLabel"
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stage.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(statusLabel, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
            Text(stage.theme, style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(Res.string.stage_question_progress, stage.correctAnswers, stage.totalQuestions),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun learningErrorText(error: LearningError): String = stringResource(
    when (error) {
        LearningError.PROFILE_NOT_STARTED -> Res.string.error_profile_required
        LearningError.UNKNOWN_LESSON,
        LearningError.LESSON_NOT_IN_PROGRESS,
        LearningError.UNKNOWN_TOPIC,
        LearningError.REVIEW_ITEM_UNAVAILABLE -> Res.string.error_lesson_unavailable
        LearningError.LESSON_LOCKED -> Res.string.error_lesson_locked
        LearningError.ANOTHER_LESSON_IN_PROGRESS -> Res.string.error_active_lesson
        LearningError.INVALID_OPTION -> Res.string.error_lesson_unavailable
        LearningError.ANSWERS_INCOMPLETE -> Res.string.error_lesson_unavailable
        LearningError.STORAGE_FAILURE -> Res.string.error_storage
    },
)
