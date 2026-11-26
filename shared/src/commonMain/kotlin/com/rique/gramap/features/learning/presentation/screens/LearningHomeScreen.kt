package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.core.designsystem.components.GramapButton
import com.rique.gramap.core.designsystem.theme.GramapTheme
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.model.FOUNDATION_WORLD_ID
import com.rique.gramap.features.learning.presentation.model.WorldProgressUi
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeState
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_continue_learning
import gramap.shared.generated.resources.action_open_review
import gramap.shared.generated.resources.action_open_statistics
import gramap.shared.generated.resources.action_text_correction
import gramap.shared.generated.resources.action_save_name
import gramap.shared.generated.resources.action_start_learning
import gramap.shared.generated.resources.app_title
import gramap.shared.generated.resources.home_profile_title
import gramap.shared.generated.resources.home_learning_title
import gramap.shared.generated.resources.home_tools_title
import gramap.shared.generated.resources.stage_world_progress
import gramap.shared.generated.resources.world_subtitle
import gramap.shared.generated.resources.display_name_optional
import gramap.shared.generated.resources.error_active_lesson
import gramap.shared.generated.resources.error_lesson_locked
import gramap.shared.generated.resources.error_lesson_unavailable
import gramap.shared.generated.resources.error_profile_required
import gramap.shared.generated.resources.error_storage
import gramap.shared.generated.resources.onboarding_description
import gramap.shared.generated.resources.onboarding_title
import gramap.shared.generated.resources.pilot_complete
import gramap.shared.generated.resources.pilot_title
import gramap.shared.generated.resources.profile_default_name
import gramap.shared.generated.resources.profile_level
import gramap.shared.generated.resources.profile_welcome
import gramap.shared.generated.resources.profile_xp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LearningHomeRoot(
    onOpenMap: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenReview: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenTextCorrection: () -> Unit,
    viewModel: LearningHomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(LearningHomeAction.RetryLoad)
    }
    LearningHomeScreen(
        state = state,
        onAction = viewModel::onAction,
        onOpenLesson = onOpenLesson,
        onOpenMap = onOpenMap,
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
    onOpenMap: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val worlds = state.worlds.ifEmpty {
        listOf(
            WorldProgressUi(
                FOUNDATION_WORLD_ID,
                stringResource(Res.string.pilot_title),
                stringResource(Res.string.world_subtitle),
                state.stages.count { it.availability == LessonAvailability.COMPLETED },
                state.stages.size,
                isPilot = true,
            ),
        )
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (state.isProfileStarted) {
                TopAppBar(title = {
                    Text(stringResource(Res.string.app_title), style = MaterialTheme.typography.titleLarge)
                })
            }
        },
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
                modifier = Modifier.fillMaxSize().padding(padding).safeDrawingPadding(),
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    HomeGreeting(
                        displayName = state.displayName ?: stringResource(Res.string.profile_default_name),
                        level = state.level,
                        xpTotal = state.xpTotal,
                    )
                }
                state.continueLessonId?.let { lessonId ->
                    item {
                        GramapButton(
                            onClick = { onOpenLesson(lessonId) },
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(Res.string.action_continue_learning),
                        )
                    }
                }
                item {
                    HomeShortcut(
                        label = stringResource(Res.string.action_open_review),
                        icon = Icons.Outlined.Refresh,
                        onClick = onOpenReview,
                    )
                }
                item {
                    Text(
                        stringResource(Res.string.home_learning_title),
                        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                items(worlds, key = { it.id }) { world ->
                    WorldCard(world = world, onClick = { onOpenMap(world.id) })
                }
                item {
                    Text(
                        stringResource(Res.string.home_tools_title),
                        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                item {
                    HomeShortcut(
                        label = stringResource(Res.string.action_text_correction),
                        icon = Icons.AutoMirrored.Outlined.Chat,
                        onClick = onOpenTextCorrection,
                    )
                }
                item {
                    HomeShortcut(
                        label = stringResource(Res.string.action_open_statistics),
                        icon = Icons.Outlined.BarChart,
                        onClick = onOpenStatistics,
                    )
                }
                item {
                    ProfileEditor(
                        displayNameDraft = state.displayNameDraft,
                        onNameChange = { onAction(LearningHomeAction.DisplayNameChanged(it)) },
                        onSaveName = { onAction(LearningHomeAction.SaveDisplayName) },
                    )
                }
                state.blockedMessage?.let { message ->
                    item {
                        Text(
                            message,
                            modifier = Modifier.fillMaxWidth(),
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
private fun WorldCard(
    world: WorldProgressUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surfaceContainerLowest),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeIcon(Icons.AutoMirrored.Outlined.MenuBook)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(world.title, style = MaterialTheme.typography.titleMedium)
                    Text(world.theme, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (world.totalPhases > 0) {
                LinearProgressIndicator(
                    progress = { world.completedPhases.toFloat() / world.totalPhases },
                    modifier = Modifier.fillMaxWidth(),
                    trackColor = colors.surfaceContainerHigh,
                )
                Text(
                    text = if (world.isPilot && world.completedPhases == world.totalPhases) {
                        stringResource(Res.string.pilot_complete)
                    } else {
                        stringResource(Res.string.stage_world_progress, world.completedPhases, world.totalPhases)
                    },
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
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
        modifier = modifier.imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = MaterialTheme.shapes.large,
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                modifier = Modifier.padding(24.dp).size(52.dp),
            )
        }
        Text(
            stringResource(Res.string.onboarding_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(Res.string.onboarding_description),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        OutlinedTextField(
            value = displayName,
            onValueChange = onNameChange,
            label = { Text(stringResource(Res.string.display_name_optional)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) {
            Text(learningErrorText(error), color = MaterialTheme.colorScheme.error)
        }
        GramapButton(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Res.string.action_start_learning),
        )
    }
}

@Composable
private fun HomeGreeting(
    displayName: String,
    level: Int,
    xpTotal: Long,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(Res.string.profile_welcome, displayName),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileMetric(stringResource(Res.string.profile_level, level), Modifier.weight(1f))
                ProfileMetric(stringResource(Res.string.profile_xp, xpTotal), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileMetric(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(label, Modifier.padding(8.dp), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ProfileEditor(
    displayNameDraft: String,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(Res.string.home_profile_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
                value = displayNameDraft,
                onValueChange = onNameChange,
                label = { Text(stringResource(Res.string.display_name_optional)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = onSaveName, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(Res.string.action_save_name))
            }
        }
    }
}

@Composable
private fun HomeShortcut(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeIcon(icon)
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HomeIcon(icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.padding(10.dp).size(22.dp))
    }
}

@Preview(name = "Início", widthDp = 360, heightDp = 780)
@Composable
private fun LearningHomePreview() {
    GramapTheme {
        LearningHomeScreen(
            state = LearningHomeState(
                isLoading = false,
                isProfileStarted = true,
                displayName = "Lucas",
                xpTotal = 120,
                continueLessonId = "sample",
                worlds = listOf(
                    WorldProgressUi(FOUNDATION_WORLD_ID, "O Alicerce", "Fonética e ortografia", 4, 9, isPilot = false),
                    WorldProgressUi("o-imperio-das-palavras", "O Império das Palavras", "Classes de palavras", 0, 10, isPilot = false),
                ),
            ),
            onAction = {},
            onOpenLesson = {},
            onOpenReview = {},
            onOpenTextCorrection = {},
        )
    }
}

@Preview(name = "Piloto concluído", widthDp = 320)
@Composable
private fun CompletedPilotCardPreview() {
    GramapTheme {
        WorldCard(
            world = WorldProgressUi(FOUNDATION_WORLD_ID, "O Alicerce", "Fonética e ortografia", 3, 3, isPilot = true),
            onClick = {},
        )
    }
}

@Preview(name = "Mundo sem fases", widthDp = 320)
@Composable
private fun WorldWithoutPhasesCardPreview() {
    GramapTheme {
        WorldCard(
            world = WorldProgressUi(FOUNDATION_WORLD_ID, "O Alicerce", "Fonética e ortografia", 0, 0, isPilot = true),
            onClick = {},
        )
    }
}

@Preview(name = "Primeiro acesso", widthDp = 360, heightDp = 640)
@Composable
private fun OnboardingPreview() {
    GramapTheme {
        OnboardingPanel(displayName = "", error = null, onNameChange = {}, onStart = {})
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
