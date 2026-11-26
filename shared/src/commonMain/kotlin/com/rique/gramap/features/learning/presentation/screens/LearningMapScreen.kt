package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.SvgAsset
import com.rique.gramap.core.designsystem.components.GramapButton
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.model.PhaseUi
import com.rique.gramap.features.learning.presentation.viewmodel.LearningMapAction
import com.rique.gramap.features.learning.presentation.viewmodel.LearningMapState
import com.rique.gramap.features.learning.presentation.viewmodel.LearningMapViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_open_stage_map
import gramap.shared.generated.resources.phase_accessibility_description
import gramap.shared.generated.resources.phase_lessons_progress
import gramap.shared.generated.resources.phase_prerequisite
import gramap.shared.generated.resources.phase_lesson_status
import gramap.shared.generated.resources.action_continue
import gramap.shared.generated.resources.action_go_to_current
import gramap.shared.generated.resources.action_retry
import gramap.shared.generated.resources.action_retry_load
import gramap.shared.generated.resources.back_to_worlds
import gramap.shared.generated.resources.pilot_subtitle
import gramap.shared.generated.resources.stage_accessibility_description
import gramap.shared.generated.resources.stage_completed_detail
import gramap.shared.generated.resources.stage_correct_answers
import gramap.shared.generated.resources.stage_completed_title
import gramap.shared.generated.resources.stage_current_title
import gramap.shared.generated.resources.stage_current_detail
import gramap.shared.generated.resources.stage_locked_title
import gramap.shared.generated.resources.stage_locked_detail_generic
import gramap.shared.generated.resources.stage_map_empty
import gramap.shared.generated.resources.stage_map_load_error
import gramap.shared.generated.resources.stage_number
import gramap.shared.generated.resources.stage_question_progress
import gramap.shared.generated.resources.stage_topic_title
import gramap.shared.generated.resources.stage_world_progress
import gramap.shared.generated.resources.stage_status_completed
import gramap.shared.generated.resources.stage_status_current
import gramap.shared.generated.resources.stage_status_locked
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlinx.coroutines.launch

private val MapInk = Color(0xFF29231F)
private val MapCream = Color(0xFFFFF9F1)
private val MapSkyTop = Color(0xFFA8DFF2)
private val MapSkyBottom = Color(0xFFE6F6FB)
private val MapOrange = Color(0xFFFF7843)
private val MapTeal = Color(0xFF2AB5A8)
private val MapBlue = Color(0xFF5F7FD0)
private val MapMuted = Color(0xFF6F6258)

@Composable
fun LearningMapRoot(
    onBack: () -> Unit,
    onContinue: (String) -> Unit,
    viewModel: LearningMapViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(LearningMapAction.RetryLoad)
    }
    LearningMapScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        onContinue = onContinue,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningMapScreen(
    state: LearningMapState,
    onAction: (LearningMapAction) -> Unit,
    onBack: () -> Unit,
    onContinue: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stages = state.stages
    val selectedId = state.selectedStageId
    val isLoading = state.isLoading
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val selectedIndex = stages.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    val selected = stages.getOrNull(selectedIndex)
    val completedCount = stages.count { it.availability == LessonAvailability.COMPLETED }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MapCream,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(state.worldTitle ?: stringResource(Res.string.action_open_stage_map), color = MapInk, fontSize = 19.sp)
                        val subtitle = if (state.isPilot) stringResource(Res.string.pilot_subtitle) else state.worldTheme
                        subtitle?.let { Text(it, color = MapMuted, fontSize = 13.sp) }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp).size(48.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(15.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0E2D6)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.back_to_worlds), tint = MapInk)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MapCream),
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            if (selected != null && !isLoading && state.error == null) {
                key(selected.id) {
                    PhaseDetailPanel(
                        stage = selected,
                        number = selectedIndex + 1,
                        completedCount = completedCount,
                        totalCount = stages.size,
                        isPilot = state.isPilot,
                        onContinue = onContinue,
                    )
                }
            }
        },
    ) { padding ->
        when {
            isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                Text(stringResource(Res.string.stage_map_load_error), color = MaterialTheme.colorScheme.error)
                Button(onClick = { onAction(LearningMapAction.RetryLoad) }) {
                    Text(stringResource(Res.string.action_retry_load))
                }
            }
            stages.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.stage_map_empty), color = MapMuted)
            }
            else -> BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
                val viewportHeight = maxHeight
                val mapUnitHeight = if (state.isPilot) viewportHeight else maxOf(viewportHeight, 560.dp)
                val contentHeight = mapUnitHeight * (1.12f + (stages.size - 3).coerceAtLeast(0) * .20f)
                val density = LocalDensity.current
                val currentIndex = stages.indexOfFirst { it.availability == LessonAvailability.CURRENT }
                    .takeIf { it >= 0 } ?: stages.indexOfFirst { it.availability != LessonAvailability.LOCKED }.coerceAtLeast(0)
                val currentTopPx = with(density) { (mapUnitHeight * stageTop(currentIndex, stages.size)).toPx() }
                val viewportHeightPx = with(density) { viewportHeight.toPx() }
                val showCurrentShortcut by remember(currentTopPx, viewportHeightPx, scrollState.value) {
                    derivedStateOf {
                        currentTopPx < scrollState.value || currentTopPx > scrollState.value + viewportHeightPx * .65f
                    }
                }
                LaunchedEffect(currentIndex, viewportHeightPx, stages.size) {
                    val target = (currentTopPx - viewportHeightPx * .38f).coerceAtLeast(0f).toInt()
                    if (target > 0) scrollState.animateScrollTo(target.coerceAtMost(scrollState.maxValue))
                }
                Box(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(scrollState),
                    ) {
                        Column(
                            Modifier.fillMaxWidth().height(contentHeight),
                        ) {
                            IslandMap(
                                stages = stages,
                                selectedId = selectedId,
                                viewportHeight = mapUnitHeight,
                                isPilot = state.isPilot,
                                modifier = Modifier.fillMaxSize(),
                                onStageClick = { stage -> onAction(LearningMapAction.SelectStage(stage.id)) },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = showCurrentShortcut,
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).zIndex(1f),
                    ) {
                        FilledTonalButton(
                            onClick = {
                                coroutineScope.launch {
                                    val target = (currentTopPx - viewportHeightPx * .38f).coerceAtLeast(0f).toInt()
                                    scrollState.animateScrollTo(target.coerceAtMost(scrollState.maxValue))
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(stringResource(Res.string.action_go_to_current))
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun IslandMap(
    stages: List<PhaseUi>,
    selectedId: String?,
    viewportHeight: androidx.compose.ui.unit.Dp,
    isPilot: Boolean,
    modifier: Modifier = Modifier,
    onStageClick: (PhaseUi) -> Unit,
) {
    BoxWithConstraints(
        modifier.background(Brush.verticalGradient(listOf(MapSkyTop, MapSkyBottom))),
    ) {
        val width = maxWidth
        val pulse = rememberInfiniteTransition(label = "current-stage-pulse")
        val haloScale by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 1.23f,
            animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "current-stage-halo-scale",
        )
        val haloAlpha by pulse.animateFloat(
            initialValue = .4f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "current-stage-halo-alpha",
        )
        val bandHeight = viewportHeight
        val bandCount = (stages.size + 1) / 2 + 1
        repeat(bandCount) { band ->
            val y = bandHeight * band
            SvgAsset("nuvem", Modifier.offset((-20).dp, y + viewportHeight * .035f).width(width * .19f).height(width * .11f))
            SvgAsset("nuvem", Modifier.offset(width * .72f, y + viewportHeight * .08f).width(width * .25f).height(width * .14f))
            SvgAsset("nuvem", Modifier.offset(width * .76f, y + viewportHeight * .53f).width(width * .22f).height(width * .13f))
            SvgAsset("nuvem", Modifier.offset((-width.value * .02f).dp, y + viewportHeight * .62f).width(width * .21f).height(width * .12f))
        }

        Canvas(Modifier.fillMaxSize()) {
            if (stages.size > 1) {
                val centers = stages.indices.map { index ->
                    OffsetPoint(
                        x = size.width * stageCenterX(index),
                        y = with(this) { viewportHeight.toPx() * stageTop(index, stages.size) + 36.dp.toPx() },
                    )
                }
                val path = Path().apply {
                    moveTo(centers.first().x, centers.first().y)
                    centers.zipWithNext().forEach { (start, end) ->
                        val middleY = (start.y + end.y) / 2f
                        cubicTo(start.x, middleY, end.x, middleY, end.x, end.y)
                    }
                }
                drawPath(path, Color.White.copy(alpha = .96f), style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                drawPath(path, Color(0xFF91C7D4), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                stages.zipWithNext().forEachIndexed { index, pair ->
                    if (pair.first.availability == LessonAvailability.COMPLETED) {
                        val from = centers[index]
                        val to = centers[index + 1]
                        val litSegment = Path().apply {
                            moveTo(from.x, from.y)
                            val middleY = (from.y + to.y) / 2f
                            cubicTo(from.x, middleY, to.x, middleY, to.x, to.y)
                        }
                        drawPath(litSegment, MapTeal, style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }
        }

        // Ilha decorativa de destino, sem representar uma fase adicional.
        SvgAsset(
            "ilha_a",
            Modifier.offset(width * .60f, viewportHeight * .025f).width(width * .34f).height(viewportHeight * .20f),
        )
        Text("☆", Modifier.offset(width * .72f, viewportHeight * .005f), color = Color(0xFFF4A900), fontSize = 39.sp)

        stages.forEachIndexed { index, stage ->
            val islandWidth = width * islandWidthFraction(index)
            val islandHeight = viewportHeight * islandHeightFraction(index)
            val top = viewportHeight * stageTop(index, stages.size)
            SvgAsset(
                "ilha_a",
                Modifier.offset(width * stageCenterX(index) - islandWidth / 2, top - 16.dp)
                    .width(islandWidth).height(islandHeight),
            )
        }

        stages.forEachIndexed { index, stage ->
            StageMarker(
                stage = stage,
                number = index + 1,
                selected = stage.id == selectedId,
                isPilot = isPilot,
                haloScale = haloScale,
                haloAlpha = haloAlpha,
                onClick = { onStageClick(stage) },
                modifier = Modifier.offset(
                    x = width * stageCenterX(index) - 38.dp,
                    y = viewportHeight * stageTop(index, stages.size),
                ),
            )
        }
    }
}

private data class OffsetPoint(val x: Float, val y: Float)

private fun stageCenterX(index: Int): Float = listOf(.30f, .66f, .36f, .72f)[index % 4]

private fun stageTop(index: Int, stageCount: Int): Float =
    if (stageCount <= 3) {
        listOf(.77f, .47f, .16f)[index.coerceIn(0, 2)]
    } else {
        .16f + .20f * (stageCount - 1 - index)
    }

private fun islandWidthFraction(index: Int): Float = listOf(.46f, .39f, .43f, .31f)[index % 4]
private fun islandHeightFraction(index: Int): Float = listOf(.25f, .22f, .22f, .17f)[index % 4]

@Composable
private fun StageMarker(
    stage: PhaseUi,
    number: Int,
    selected: Boolean,
    isPilot: Boolean,
    haloScale: Float,
    haloAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCurrent = stage.availability == LessonAvailability.CURRENT
    val isCompleted = stage.availability == LessonAvailability.COMPLETED
    val markerColor = when {
        isCurrent -> MapOrange
        isCompleted -> MapTeal
        else -> MapBlue
    }
    val markerSize = if (isCurrent) 76.dp else 66.dp
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "stage-selection-scale",
    )
    val statusLabel = when {
        isCompleted -> stringResource(Res.string.stage_status_completed)
        isCurrent -> stringResource(Res.string.stage_status_current)
        else -> stringResource(Res.string.stage_status_locked)
    }
    val accessibilityDescription = if (isPilot) {
        val lesson = stage.lessons.single()
        stringResource(
            Res.string.stage_accessibility_description,
            number, stage.title, statusLabel, lesson.answeredQuestions, lesson.totalQuestions,
        )
    } else {
        stringResource(
            Res.string.phase_accessibility_description,
            number, stage.title, statusLabel, stage.completedLessons, stage.lessons.size,
        )
    }
    Column(
        modifier = modifier.size(width = 76.dp, height = 106.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
                role = Role.Button
                this.selected = selected
            }
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(markerSize).scale(selectedScale), contentAlignment = Alignment.Center) {
            if (isCurrent) {
                Box(Modifier.size(markerSize).scale(haloScale).border(2.dp, MapOrange.copy(alpha = haloAlpha), CircleShape))
            }
            if (selected) {
                Box(Modifier.size(markerSize + 10.dp).border(2.dp, Color(0xFFFFD46A), CircleShape))
            }
            Box(
                Modifier.size(markerSize - 8.dp).shadow(2.dp, CircleShape).clip(CircleShape)
                    .background(Color.White).padding(5.dp).clip(CircleShape).background(markerColor),
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(targetState = stage.availability, animationSpec = tween(180), label = "stage-state-icon") { availability ->
                    when (availability) {
                        LessonAvailability.COMPLETED -> Icon(Icons.Default.Check, null, tint = MapInk, modifier = Modifier.size(31.dp))
                        LessonAvailability.CURRENT -> Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = MapInk, modifier = Modifier.size(28.dp))
                        LessonAvailability.LOCKED -> Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
        Text(
            stringResource(Res.string.stage_number, number),
            Modifier.padding(top = 3.dp).clip(RoundedCornerShape(20.dp)).background(Color.White)
                .padding(horizontal = 12.dp, vertical = 3.dp),
            color = MapInk,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun PhaseDetailPanel(
    stage: PhaseUi,
    number: Int,
    completedCount: Int,
    totalCount: Int,
    isPilot: Boolean,
    onContinue: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val blocked = stage.availability == LessonAvailability.LOCKED
    val completed = stage.availability == LessonAvailability.COMPLETED
    val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val panelHeight = if (windowHeight > 0.dp) minOf(300.dp, windowHeight * .52f) else 300.dp
    Column(
        modifier.fillMaxWidth().background(MapCream).navigationBarsPadding().padding(top = 12.dp)
            .shadow(5.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(Color.White)
            .heightIn(max = panelHeight).verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    stringResource(Res.string.stage_topic_title, number, stage.title),
                    color = MapInk,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    when {
                        blocked -> stringResource(Res.string.stage_locked_title)
                        completed -> stringResource(Res.string.stage_completed_title)
                        else -> stringResource(Res.string.stage_current_title)
                    },
                    color = MapMuted,
                    fontSize = 12.sp,
                )
                Text(
                    when {
                        blocked && !isPilot && stage.blockingPhaseTitle != null ->
                            stringResource(Res.string.phase_prerequisite, stage.blockingPhaseTitle)
                        blocked -> stringResource(Res.string.stage_locked_detail_generic)
                        completed -> stringResource(Res.string.stage_completed_detail)
                        else -> stringResource(Res.string.stage_current_detail)
                    },
                    color = MapMuted,
                    fontSize = 13.sp,
                )
            }
            if (blocked) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MapBlue, modifier = Modifier.size(25.dp))
            }
        }
        val pilotLesson = stage.lessons.singleOrNull().takeIf { isPilot }
        val done = pilotLesson?.answeredQuestions ?: stage.completedLessons
        val total = pilotLesson?.totalQuestions ?: stage.lessons.size
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else done.toFloat() / total },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
            color = MapTeal,
            trackColor = Color(0xFFEDE7E1),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (pilotLesson != null) {
                stringResource(Res.string.stage_question_progress, done, total) +
                    " · " + stringResource(Res.string.stage_correct_answers, pilotLesson.correctAnswers)
            } else {
                stringResource(Res.string.phase_lessons_progress, done, total)
            },
            color = MapMuted,
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(10.dp))
        if (pilotLesson != null) {
            if (!blocked) {
                GramapButton(
                    onClick = { onContinue(pilotLesson.id) },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(if (completed) Res.string.action_retry else Res.string.action_continue),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                stage.lessons.forEach { lesson ->
                    val status = stringResource(when (lesson.availability) {
                        LessonAvailability.COMPLETED -> Res.string.stage_status_completed
                        LessonAvailability.CURRENT -> Res.string.action_continue
                        LessonAvailability.LOCKED -> Res.string.stage_status_locked
                    })
                    OutlinedButton(
                        onClick = { onContinue(lesson.id) },
                        enabled = !blocked && lesson.availability != LessonAvailability.LOCKED,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(Res.string.phase_lesson_status, lesson.title, status))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End) {
            Text(
                stringResource(Res.string.stage_world_progress, completedCount, totalCount),
                color = MapMuted,
                fontSize = 12.sp,
            )
        }
    }
}
