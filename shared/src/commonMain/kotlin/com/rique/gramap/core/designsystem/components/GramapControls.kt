package com.rique.gramap.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rique.gramap.core.designsystem.theme.GramapInk
import com.rique.gramap.core.designsystem.theme.GramapOrange
import com.rique.gramap.core.designsystem.theme.GramapTheme
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_continue
import gramap.shared.generated.resources.action_return_to_phases
import gramap.shared.generated.resources.statistics_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GramapButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = GramapOrange, contentColor = GramapInk),
    ) {
        Text(label, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GramapTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backDescription: String = stringResource(Res.string.action_return_to_phases),
) {
    TopAppBar(
        title = {
            Text(
                title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
        },
        modifier = modifier,
        navigationIcon = {
            Box(Modifier.padding(start = 8.dp, end = 4.dp)) {
                OutlinedIconButton(
                    onClick = onBack,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backDescription)
                }
            }
        },
    )
}

@Preview
@Composable
private fun GramapButtonPreview() {
    GramapTheme { GramapButton(onClick = {}, label = stringResource(Res.string.action_continue)) }
}

@Preview
@Composable
private fun DisabledGramapButtonPreview() {
    GramapTheme {
        GramapButton(onClick = {}, enabled = false, label = stringResource(Res.string.action_continue))
    }
}

@Preview
@Composable
private fun GramapTopBarPreview() {
    GramapTheme { GramapTopBar(stringResource(Res.string.statistics_title), onBack = {}) }
}
