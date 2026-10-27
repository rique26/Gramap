package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.SvgAsset
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.presentation.viewmodel.LearningHomeViewModel
import com.rique.gramap.features.learning.presentation.viewmodel.LessonStageUi
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LearningMapRoot(
    onBack: () -> Unit,
    onContinue: (String) -> Unit,
    viewModel: LearningHomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LearningMapScreen(
        stages = state.stages,
        continueLessonId = state.continueLessonId,
        isLoading = state.isLoading,
        onBack = onBack,
        onContinue = onContinue,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningMapScreen(
    stages: List<LessonStageUi>,
    continueLessonId: String?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onContinue: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(stages, continueLessonId) {
        selectedIndex = stages.indexOfFirst { it.id == continueLessonId }.takeIf { it >= 0 }
            ?: stages.indexOfFirst { it.availability == LessonAvailability.CURRENT }.takeIf { it >= 0 }
            ?: stages.lastIndex.coerceAtLeast(0)
    }
    val selected = stages.getOrNull(selectedIndex)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("O Alicerce") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") } },
            )
        },
        bottomBar = {
            if (selected != null && !isLoading) {
                PhaseDetailPanel(stage = selected, onContinue = { onContinue(selected.id) })
            }
        },
    ) { padding ->
        when {
            isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            stages.isEmpty() -> Text("Nenhuma fase disponível.", Modifier.padding(padding).padding(24.dp))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Mapa de fases", style = MaterialTheme.typography.headlineSmall)
                        Text("Conclua os exercícios para abrir a próxima fase.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                itemsIndexed(stages, key = { _, stage -> stage.id }) { index, stage ->
                    Column {
                        MapNode(
                            stage = stage,
                            index = index,
                            isSelected = selectedIndex == index,
                            onClick = { selectedIndex = index },
                        )
                        if (index < stages.lastIndex) MapConnector(fromLeft = index % 2 == 0)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapConnector(fromLeft: Boolean) {
    val pathColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(42.dp)) {
        val startX = if (fromLeft) size.width * 0.24f else size.width * 0.76f
        val endX = if (fromLeft) size.width * 0.76f else size.width * 0.24f
        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(startX, size.height * 0.72f, endX, size.height * 0.28f, endX, size.height)
        }
        drawPath(path, pathColor, style = Stroke(width = 5.dp.toPx()))
    }
}

@Composable
private fun MapNode(stage: LessonStageUi, index: Int, isSelected: Boolean, onClick: () -> Unit) {
    val status = when (stage.availability) {
        LessonAvailability.COMPLETED -> "Concluída"
        LessonAvailability.CURRENT -> "Fase atual"
        LessonAvailability.LOCKED -> "Bloqueada"
    }
    val nodeColor = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (index % 2 != 0) Spacer(Modifier.weight(1f))
        Card(
            onClick = onClick,
            modifier = Modifier.size(width = 170.dp, height = 150.dp).semantics(mergeDescendants = true) {
                contentDescription = "Fase ${index + 1}, ${stage.title}, $status, ${stage.answeredQuestions} de ${stage.totalQuestions} exercícios respondidos"
                role = Role.Button
                selected = isSelected
            },
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                SvgAsset("ilha_a", Modifier.fillMaxSize())
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(bottom = 22.dp),
                ) {
                    Box(Modifier.size(50.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) { drawCircle(nodeColor) }
                        Icon(
                            imageVector = when (stage.availability) {
                                LessonAvailability.COMPLETED -> Icons.Default.Check
                                LessonAvailability.CURRENT -> Icons.Default.PlayArrow
                                LessonAvailability.LOCKED -> Icons.Default.Lock
                            },
                            contentDescription = status,
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(
                        stage.title,
                        modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface).padding(horizontal = 9.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                    )
                }
            }
        }
        if (index % 2 == 0) Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun PhaseDetailPanel(stage: LessonStageUi, onContinue: () -> Unit) {
    val available = stage.availability != LessonAvailability.LOCKED
    val status = when (stage.availability) {
        LessonAvailability.COMPLETED -> "Fase concluída"
        LessonAvailability.CURRENT -> "Fase atual"
        LessonAvailability.LOCKED -> "Fase bloqueada"
    }
    Card(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "${stage.title}. ${stage.answeredQuestions} de ${stage.totalQuestions} exercícios respondidos."
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stage.title, style = MaterialTheme.typography.titleLarge)
            Text(status, style = MaterialTheme.typography.labelLarge)
            Text(
                "${stage.answeredQuestions} de ${stage.totalQuestions} exercícios respondidos · ${stage.correctAnswers} acertos",
                style = MaterialTheme.typography.bodyLarge,
            )
            if (!available) Text("Conclua a fase anterior para liberar esta lição.", style = MaterialTheme.typography.bodyMedium)
            else Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (stage.availability == LessonAvailability.COMPLETED) "Refazer fase" else "Continuar")
            }
        }
    }
}
