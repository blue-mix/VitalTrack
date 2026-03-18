package com.bluemix.vitals.presentation.vitalrecord

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bluemix.vitals.domain.model.AlertSeverity
import com.bluemix.vitals.domain.model.VitalEvaluator
import com.bluemix.vitals.presentation.patient.ui.StatusBadge
import org.koin.androidx.compose.koinViewModel
import ui.AppTheme
import ui.components.Button
import ui.components.ButtonVariant
import ui.components.HorizontalDivider
import ui.components.Scaffold
import ui.components.Text
import ui.components.card.Card
import ui.components.card.CardDefaults
import ui.components.textfield.TextField
import ui.components.topbar.TopBar


@Composable
fun AddVitalRecordScreen(
    patientId: Long,
    onNavigateBack: () -> Unit,
    viewModel: AddVitalRecordViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(patientId) {
        viewModel.loadPatient(patientId)
    }

    // Navigate back after success is dismissed
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess && !uiState.showEvaluationResult) {
            viewModel.onSuccessNavigated()
            onNavigateBack()
        }
    }

    // Evaluation result dialog shown after save
    if (uiState.showEvaluationResult) {
        EvaluationResultDialog(
            summary = uiState.evaluationSummary,
            onDismiss = {
                viewModel.onEvaluationResultDismissed()
                onNavigateBack()
            }
        )
    }

    Scaffold(
        topBar = {
            TopBar {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("Record Vitals", style = AppTheme.typography.h2)
                    uiState.patient?.let {
                        Text(
                            it.name.uppercase(),
                            style = AppTheme.typography.label2,
                            color = AppTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Section: Basic Metrics
            VitalFormGroup(title = "Core Vitals") {
                VitalTextField(
                    value = uiState.temperatureText,
                    onValueChange = viewModel::onTemperatureChange,
                    label = "Temperature",
                    unit = "°F",
                    placeholder = "97.0 – 99.5",
                    error = uiState.temperatureError,
                    preview = uiState.temperaturePreview
                )

                VitalTextField(
                    value = uiState.pulseText,
                    onValueChange = viewModel::onPulseChange,
                    label = "Pulse",
                    unit = "BPM",
                    placeholder = "60 – 100",
                    error = uiState.pulseError,
                    preview = uiState.pulsePreview
                )
            }

            // Section: Respiratory & Oxygen
            VitalFormGroup(title = "Respiratory") {
                VitalTextField(
                    value = uiState.respiratoryRateText,
                    onValueChange = viewModel::onRespiratoryRateChange,
                    label = "Respiratory Rate",
                    unit = "br/min",
                    placeholder = "12 – 20",
                    error = uiState.respiratoryRateError,
                    preview = uiState.respiratoryRatePreview
                )

                VitalTextField(
                    value = uiState.spo2Text,
                    onValueChange = viewModel::onSpo2Change,
                    label = "Oxygen Saturation",
                    unit = "SpO₂ %",
                    placeholder = "95 – 100",
                    error = uiState.spo2Error,
                    preview = uiState.spo2Preview
                )
            }

            // Section: Blood Pressure
            VitalFormGroup(title = "Blood Pressure") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VitalTextField(
                        value = uiState.systolicText,
                        onValueChange = viewModel::onSystolicChange,
                        label = "Systolic",
                        unit = "mmHg",
                        placeholder = "120",
                        error = uiState.systolicError,
                        preview = uiState.systolicPreview,
                        modifier = Modifier.weight(1f)
                    )
                    VitalTextField(
                        value = uiState.diastolicText,
                        onValueChange = viewModel::onDiastolicChange,
                        label = "Diastolic",
                        unit = "mmHg",
                        placeholder = "80",
                        error = uiState.diastolicError,
                        preview = uiState.diastolicPreview,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Action Footer
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.submissionError?.let { error ->
                    Text(
                        text = error,
                        color = AppTheme.colors.error,
                        style = AppTheme.typography.body2
                    )
                }

                Button(
                    text = if (uiState.isSubmitting) "SAVING..." else "SAVE VITALS",
                    variant = ButtonVariant.Primary,
                    onClick = viewModel::onSubmit,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun VitalFormGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = AppTheme.typography.label3,
            color = AppTheme.colors.textSecondary
        )
        content()
    }
}

@Composable
private fun VitalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    placeholder: String,
    error: String?,
    preview: AlertSeverity?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("$label ($unit)", style = AppTheme.typography.label2) },
            placeholder = { Text(placeholder, style = AppTheme.typography.body2) },
            isError = error != null,
            supportingText = error?.let { { Text(it, style = AppTheme.typography.body3) } },
            modifier = Modifier.weight(1f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        // Live feedback is a crucial clinical feature; we make it more visible
        if (preview != null) {
            Box(modifier = Modifier.padding(top = 28.dp)) { // Align with the input field box
                StatusBadge(status = preview)
            }
        }
    }
}

@Composable
private fun EvaluationResultDialog(
    summary: List<VitalEvaluator.EvaluationSummary>,
    onDismiss: () -> Unit
) {
    val hasCritical = summary.any { it.status == AlertSeverity.CRITICAL }
    val accentColor = if (hasCritical) AppTheme.colors.error else AppTheme.colors.tertiary

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(AppTheme.colors.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(accentColor, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (hasCritical) "CRITICAL FINDINGS" else "EVALUATION SUMMARY",
                        style = AppTheme.typography.label1,
                        color = accentColor
                    )
                }

                Spacer(Modifier.height(20.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    summary.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.vital, style = AppTheme.typography.body2)
                                Text(
                                    item.message,
                                    style = AppTheme.typography.label3,
                                    color = AppTheme.colors.textSecondary
                                )
                            }
                            // The actual value recorded
                            Text(
                                text = item.value,
                                style = AppTheme.typography.h4,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            StatusBadge(item.status)
                        }
                        HorizontalDivider(color = AppTheme.colors.outline.copy(alpha = 0.5f))
                    }
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    text = "CONTINUE",
                    variant = ButtonVariant.Primary,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}