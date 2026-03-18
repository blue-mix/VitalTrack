package com.bluemix.vitals.presentation.patient.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bluemix.vitals.domain.model.Gender
import com.bluemix.vitals.presentation.patient.vm.AddEditPatientViewModel
import org.koin.androidx.compose.koinViewModel
import ui.AppTheme
import ui.components.Button
import ui.components.ButtonVariant
import ui.components.Scaffold
import ui.components.Text
import ui.components.textfield.TextField
import ui.components.topbar.TopBar

@Composable
fun AddEditPatientScreen(
    patientId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: AddEditPatientViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(patientId) {
        patientId?.let { viewModel.loadPatient(it) }
    }

    // Navigate back after success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.onSuccessHandled()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopBar {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Reusing the h2 for consistency with Dashboard
                    Text(
                        text = uiState.screenTitle,
                        style = AppTheme.typography.h2
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                // Using Gray50/White background for the scrollable area
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(24.dp) // Increased spacing between logical blocks
        ) {


            // Note about auto-generated UHID (only in add mode)
            if (uiState.uhid.isEmpty()) {
                Text(
                    text = "UHID will be auto-generated when you save",
                    style = AppTheme.typography.body3,
                    color = AppTheme.colors.primary.copy(alpha = 0.7f)
                )
            }


            // --- SECTION: PERSONAL DETAILS ---
            FormSection(title = "Patient Details") {
                TextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Patient Name *", style = AppTheme.typography.label2) },
                    placeholder = { Text("Enter full name", style = AppTheme.typography.body2) },
                    isError = uiState.nameError != null,
                    supportingText = uiState.nameError?.let {
                        { Text(it, style = AppTheme.typography.body3) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Age Field (Narrower)
                    TextField(
                        value = uiState.ageText,
                        onValueChange = viewModel::onAgeChange,
                        label = { Text("Age *", style = AppTheme.typography.label2) },
                        placeholder = { Text("Yrs", style = AppTheme.typography.body2) },
                        isError = uiState.ageError != null,
                        modifier = Modifier.weight(0.4f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Gender Selector (Integrated into the row)
                    Column(modifier = Modifier.weight(0.6f)) {
                        Text(
                            text = "Gender *",
                            style = AppTheme.typography.label2,
                            color = AppTheme.colors.textSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Gender.entries.forEach { gender ->
                                GenderChip(
                                    label = gender.name.lowercase()
                                        .replaceFirstChar { it.uppercase() },
                                    isSelected = uiState.gender == gender,
                                    onClick = { viewModel.onGenderChange(gender) }
                                )
                            }
                        }
                    }
                }
            }

            // --- SECTION: CONTACT ---
            FormSection(title = "Contact Information") {
                TextField(
                    value = uiState.mobile,
                    onValueChange = viewModel::onMobileChange,
                    label = { Text("Mobile Number", style = AppTheme.typography.label2) },
                    placeholder = { Text("Optional", style = AppTheme.typography.body2) },
                    isError = uiState.mobileError != null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }

            // Global Error Message
            uiState.submissionError?.let { error ->
                Text(
                    text = error,
                    color = AppTheme.colors.error,
                    style = AppTheme.typography.body2,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Action Area
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Button(
                    text = uiState.submitButtonLabel.uppercase(),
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
private fun FormSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = AppTheme.typography.label3,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
private fun GenderChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        variant = if (isSelected) ButtonVariant.Primary else ButtonVariant.PrimaryGhost,
        onClick = onClick,
        modifier = Modifier.height(40.dp)
    ) {
        Text(
            text = label,
            style = AppTheme.typography.label2
        )
    }
}
