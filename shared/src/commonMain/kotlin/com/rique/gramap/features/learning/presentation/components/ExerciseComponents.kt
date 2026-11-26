package com.rique.gramap.features.learning.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rique.gramap.core.designsystem.theme.GramapTheme
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.exercise_answer_description
import gramap.shared.generated.resources.exercise_answer_incorrect
import gramap.shared.generated.resources.feedback_correct
import gramap.shared.generated.resources.feedback_correct_answer
import gramap.shared.generated.resources.feedback_incorrect
import gramap.shared.generated.resources.question_counter
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExerciseProgress(
    position: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(Res.string.question_counter, position, total),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        LinearProgressIndicator(
            progress = { if (total > 0) (position.toFloat() / total).coerceIn(0f, 1f) else 0f },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun ExerciseAnswer(
    text: String,
    index: Int,
    isSelected: Boolean,
    isEnabled: Boolean,
    isCorrectAnswer: Boolean,
    isSelectedWrongAnswer: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    controlRole: Role = Role.RadioButton,
) {
    val colors = MaterialTheme.colorScheme
    val (background, accent) = when {
        isCorrectAnswer -> colors.tertiaryContainer to colors.tertiary
        isSelectedWrongAnswer -> colors.errorContainer to colors.error
        isSelected -> colors.primaryContainer to colors.primary
        else -> colors.surfaceContainerLowest to colors.onSurfaceVariant
    }
    val status = when {
        isCorrectAnswer -> stringResource(Res.string.feedback_correct)
        isSelectedWrongAnswer -> stringResource(Res.string.exercise_answer_incorrect)
        else -> null
    }
    val description = stringResource(Res.string.exercise_answer_description, index + 1, text)
    OutlinedCard(
        onClick = onSelect,
        enabled = isEnabled,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            selected = isSelected
            role = controlRole
            contentDescription = description
            if (status != null) stateDescription = status
        },
        border = BorderStroke(
            1.dp,
            if (isSelected || status != null) accent else colors.outlineVariant,
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = background,
            contentColor = colors.onSurface,
            disabledContainerColor = background,
            disabledContentColor = colors.onSurface,
        ),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isSelected || status != null) colors.surfaceContainerLowest else colors.surfaceVariant,
                contentColor = accent,
            ) {
                val letter = ('A' + index).toString()
                Text(
                    if (index in 0..25) letter else (index + 1).toString(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        .clearAndSetSemantics {},
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            when {
                isCorrectAnswer || (isSelected && status == null) ->
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                isSelectedWrongAnswer ->
                    Icon(Icons.Outlined.Close, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
internal fun ExerciseFeedback(
    isCorrect: Boolean,
    correctAnswer: String,
    explanation: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = if (isCorrect) colors.tertiaryContainer else colors.errorContainer,
        contentColor = if (isCorrect) colors.onTertiaryContainer else colors.onErrorContainer,
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                if (isCorrect) Icons.Outlined.Check else Icons.Outlined.Close,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(if (isCorrect) Res.string.feedback_correct else Res.string.feedback_incorrect),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (!isCorrect) {
                    Text(
                        stringResource(Res.string.feedback_correct_answer, correctAnswer),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Text(explanation, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(name = "Progresso", widthDp = 320)
@Composable
private fun ExerciseProgressPreview() {
    GramapTheme { ExerciseProgress(2, 6) }
}

@Preview(name = "Alternativas", widthDp = 320, fontScale = 1.3f)
@Composable
private fun ExerciseAnswerPreview() {
    GramapTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExerciseAnswer("Exceção", 0, false, true, false, false, {})
            ExerciseAnswer("Exceção", 0, true, true, false, false, {})
            ExerciseAnswer("Exceção", 0, false, false, true, false, {})
            ExerciseAnswer("Excessão", 1, true, false, false, true, {})
        }
    }
}

@Preview(name = "Feedback da resposta", widthDp = 320)
@Composable
private fun ExerciseFeedbackPreview() {
    GramapTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExerciseFeedback(true, "", "A grafia correta usa xc e ç.")
            ExerciseFeedback(false, "Exceção", "A grafia correta usa xc e ç.")
        }
    }
}
