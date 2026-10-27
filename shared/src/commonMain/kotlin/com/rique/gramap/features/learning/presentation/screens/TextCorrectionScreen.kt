package com.rique.gramap.features.learning.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionAction
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionState
import com.rique.gramap.features.learning.presentation.viewmodel.TextCorrectionViewModel
import gramap.shared.generated.resources.Res
import gramap.shared.generated.resources.action_new_correction
import gramap.shared.generated.resources.action_retry_correction
import gramap.shared.generated.resources.action_return_to_phases
import gramap.shared.generated.resources.action_send_correction
import gramap.shared.generated.resources.text_correction_character_count
import gramap.shared.generated.resources.text_correction_character_count_accessibility
import gramap.shared.generated.resources.text_correction_corrected
import gramap.shared.generated.resources.text_correction_description
import gramap.shared.generated.resources.text_correction_disclosure
import gramap.shared.generated.resources.text_correction_disclosure_ack
import gramap.shared.generated.resources.text_correction_error_auth
import gramap.shared.generated.resources.text_correction_error_empty
import gramap.shared.generated.resources.text_correction_error_invalid_response
import gramap.shared.generated.resources.text_correction_error_network
import gramap.shared.generated.resources.text_correction_error_profile
import gramap.shared.generated.resources.text_correction_error_service
import gramap.shared.generated.resources.text_correction_error_storage
import gramap.shared.generated.resources.text_correction_error_timeout
import gramap.shared.generated.resources.text_correction_error_too_long
import gramap.shared.generated.resources.text_correction_input_label
import gramap.shared.generated.resources.text_correction_item_title
import gramap.shared.generated.resources.text_correction_loading_quota
import gramap.shared.generated.resources.text_correction_no_errors
import gramap.shared.generated.resources.text_correction_original
import gramap.shared.generated.resources.text_correction_quota_exhausted
import gramap.shared.generated.resources.text_correction_quota_remaining
import gramap.shared.generated.resources.text_correction_quota_renewal
import gramap.shared.generated.resources.text_correction_result_intro
import gramap.shared.generated.resources.text_correction_result_title
import gramap.shared.generated.resources.text_correction_review_added
import gramap.shared.generated.resources.text_correction_review_added_one
import gramap.shared.generated.resources.text_correction_sending
import gramap.shared.generated.resources.text_correction_title
import gramap.shared.generated.resources.text_correction_topic
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TextCorrectionRoot(
    onBack: () -> Unit,
    viewModel: TextCorrectionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TextCorrectionScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextCorrectionScreen(
    state: TextCorrectionState,
    onAction: (TextCorrectionAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val characterCountDescription = stringResource(
        Res.string.text_correction_character_count_accessibility,
        state.inputCharacterCount,
    )
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.text_correction_title)) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(stringResource(Res.string.action_return_to_phases)) }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                if (state.outcome == null) {
                    Text(
                        stringResource(Res.string.text_correction_description),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    Text(
                        stringResource(Res.string.text_correction_result_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }

            item {
                when {
                    state.isQuotaExhausted -> Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(Res.string.text_correction_quota_exhausted))
                            Text(stringResource(Res.string.text_correction_quota_renewal))
                        }
                    }
                    state.quota != null -> Text(
                        stringResource(Res.string.text_correction_quota_remaining, state.quota.remainingToday),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    state.isLoadingQuota -> Text(stringResource(Res.string.text_correction_loading_quota))
                }
            }

            val outcome = state.outcome
            if (outcome != null) {
                if (outcome.corrections.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        ) {
                            Text(
                                stringResource(Res.string.text_correction_no_errors),
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            stringResource(Res.string.text_correction_result_intro),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    itemsIndexed(outcome.corrections) { index, correction ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    stringResource(Res.string.text_correction_item_title, index + 1),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(stringResource(Res.string.text_correction_original, correction.original))
                                Text(
                                    stringResource(Res.string.text_correction_corrected, correction.corrected),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    stringResource(Res.string.text_correction_topic, correction.topicName),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(correction.explanation, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        ) {
                            Text(
                                stringResource(
                                    if (outcome.corrections.size == 1) {
                                        Res.string.text_correction_review_added_one
                                    } else {
                                        Res.string.text_correction_review_added
                                    },
                                    outcome.corrections.size,
                                ),
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = { onAction(TextCorrectionAction.StartAnotherCorrection) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(Res.string.action_new_correction)) }
                }
            } else {
                item {
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = { onAction(TextCorrectionAction.InputChanged(it)) },
                        enabled = !state.isSubmitting,
                        label = { Text(stringResource(Res.string.text_correction_input_label)) },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text(
                        stringResource(Res.string.text_correction_character_count, state.inputCharacterCount),
                        color = if (state.inputCharacterCount > 500) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics {
                            contentDescription = characterCountDescription
                        },
                    )
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(Res.string.text_correction_disclosure))
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onAction(TextCorrectionAction.DisclosureToggled)
                                },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = state.disclosureAccepted,
                                    onCheckedChange = null,
                                )
                                Text(stringResource(Res.string.text_correction_disclosure_ack))
                            }
                        }
                    }
                }
                state.inputError?.takeIf { state.inputText.isNotEmpty() }?.let { inputError ->
                    item { Text(correctionErrorText(inputError), color = MaterialTheme.colorScheme.error) }
                }
                state.error?.let { error ->
                    if (error != state.inputError && error != TextCorrectionError.DAILY_QUOTA_EXHAUSTED) {
                        item { Text(correctionErrorText(error), color = MaterialTheme.colorScheme.error) }
                    }
                }
                if (state.isSubmitting) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator()
                            Text(
                                stringResource(Res.string.text_correction_sending),
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                    }
                } else if (state.error != null && state.error != TextCorrectionError.DAILY_QUOTA_EXHAUSTED) {
                    item {
                        Button(
                            onClick = {
                                onAction(
                                    if (state.inputText.isNotEmpty()) TextCorrectionAction.Retry
                                    else TextCorrectionAction.RetryQuotaLoad,
                                )
                            },
                            enabled = state.inputText.isNotEmpty() && state.disclosureAccepted || state.inputText.isEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(Res.string.action_retry_correction)) }
                    }
                } else {
                    item {
                        Button(
                            onClick = { onAction(TextCorrectionAction.Submit) },
                            enabled = state.canSubmit,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(Res.string.action_send_correction)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun correctionErrorText(error: TextCorrectionError) = stringResource(
    when (error) {
        TextCorrectionError.EMPTY_TEXT -> Res.string.text_correction_error_empty
        TextCorrectionError.TEXT_TOO_LONG -> Res.string.text_correction_error_too_long
        TextCorrectionError.DAILY_QUOTA_EXHAUSTED -> Res.string.text_correction_quota_exhausted
        TextCorrectionError.PROFILE_NOT_STARTED -> Res.string.text_correction_error_profile
        TextCorrectionError.SERVICE_NOT_CONFIGURED,
        TextCorrectionError.SERVICE_UNAVAILABLE,
        -> Res.string.text_correction_error_service
        TextCorrectionError.AUTHENTICATION_FAILED -> Res.string.text_correction_error_auth
        TextCorrectionError.NETWORK -> Res.string.text_correction_error_network
        TextCorrectionError.TIMEOUT -> Res.string.text_correction_error_timeout
        TextCorrectionError.INVALID_RESPONSE -> Res.string.text_correction_error_invalid_response
        TextCorrectionError.STORAGE_FAILURE -> Res.string.text_correction_error_storage
    },
)

@Preview
@Composable
private fun TextCorrectionScreenPreview() {
    MaterialTheme {
        TextCorrectionScreen(
            state = TextCorrectionState(
                inputText = "Enviei a mensagem a professora às 14h.",
                disclosureAccepted = true,
                isLoadingQuota = false,
                quota = TextCorrectionQuota(remainingToday = 10, resetsAtEpochMillis = Long.MAX_VALUE),
            ),
            onAction = {},
            onBack = {},
        )
    }
}
