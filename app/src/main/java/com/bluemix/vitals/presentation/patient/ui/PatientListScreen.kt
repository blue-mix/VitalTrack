package com.bluemix.vitals.presentation.patient.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.presentation.patient.vm.PatientListViewModel
import org.koin.androidx.compose.koinViewModel
import ui.AppTheme
import ui.components.AlertDialog
import ui.components.Badge
import ui.components.Button
import ui.components.ButtonVariant
import ui.components.IconButton
import ui.components.IconButtonVariant
import ui.components.Scaffold
import ui.components.Text
import ui.components.card.Card
import ui.components.card.CardDefaults
import ui.components.textfield.TextField
import ui.components.topbar.TopBar

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PatientListScreen(
    onAddPatient: () -> Unit,
    onPatientClick: (Long) -> Unit,
    viewModel: PatientListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val patients by viewModel.patients.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onUserMessageShown()
        }
    }

    if (uiState.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = viewModel::onDeleteDismissed,
            onConfirmClick = viewModel::onDeleteConfirmed,
            title = "Remove Patient Record",
            text = uiState.deleteConfirmationMessage
                ?: "Are you sure you want to delete this patient?",
            confirmButtonText = "Delete",
            dismissButtonText = "Cancel"
        )
    }

    Scaffold(
        topBar = {
            TopBar {
                Text(text = "Patients", style = AppTheme.typography.h2)
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = true, // Can be toggled based on scroll state if needed
                enter = scaleIn() + fadeIn()
            ) {
                Button(variant = ButtonVariant.Primary, onClick = onAddPatient) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("ADD PATIENT", style = AppTheme.typography.button)
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Refined Search Bar with Primary Outline
            TextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = {
                    Text(
                        "Search name or UHID…",
                        style = AppTheme.typography.body1,
                        color = AppTheme.colors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = AppTheme.colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )

            Box(modifier = Modifier.fillMaxSize()) {
                if (patients.isEmpty()) {
                    EmptyPatientsState(
                        isSearching = searchQuery.isNotEmpty(),
                        onAddPatient = onAddPatient
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(patients, key = { it.id }) { patient ->
                            Box(modifier = Modifier.animateItem(spring())) {
                                PatientCard(
                                    patient = patient,
                                    onClick = { onPatientClick(patient.id) },
                                    onDeleteClick = { viewModel.onDeletePatientClick(patient.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatientCard(
    patient: Patient,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(AppTheme.colors.surface),
        elevation = CardDefaults.elevatedCardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Patient Avatar with Gender-based Tinting
            val avatarBg = if (patient.gender.name.lowercase().contains("female"))
                AppTheme.colors.error.copy(alpha = 0.08f)
            else
                AppTheme.colors.primary.copy(alpha = 0.08f)

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(avatarBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (patient.gender.name.lowercase().contains("female"))
                        AppTheme.colors.error.copy(alpha = 0.7f)
                    else
                        AppTheme.colors.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = patient.name,
                    style = AppTheme.typography.h3,
                    color = AppTheme.colors.text
                )
                Text(
                    text = "UHID: ${patient.uhid}",
                    style = AppTheme.typography.label2,
                    color = AppTheme.colors.textSecondary
                )

                Spacer(Modifier.height(10.dp))

                // Metadata Badges using SurfaceVariant for depth
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val badgeStyle =
                        AppTheme.typography.label3.copy(color = AppTheme.colors.textSecondary)

                    Badge(containerColor = AppTheme.colors.surfaceVariant) {
                        Text(patient.gender.name.take(1), style = badgeStyle)
                    }
                    Badge(containerColor = AppTheme.colors.surfaceVariant) {
                        Text("${patient.age} Yrs", style = badgeStyle)
                    }
                    Badge(containerColor = AppTheme.colors.surfaceVariant) {
                        Text(patient.ageGroup.name, style = badgeStyle)
                    }
                }
            }

            IconButton(
                onClick = onDeleteClick,
                variant = IconButtonVariant.DestructiveOutlined,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = AppTheme.colors.error.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyPatientsState(isSearching: Boolean, onAddPatient: () -> Unit) {
    // Smooth transition between "No search results" and "No patients"
    AnimatedContent(
        targetState = isSearching,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "EmptyState"
    ) { searching ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(32.dp), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = if (searching) Icons.Default.Search else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = AppTheme.colors.outline
                )
                Text(
                    text = if (searching) "No matches for your search" else "No patient records yet",
                    style = AppTheme.typography.body1,
                    color = AppTheme.colors.textSecondary
                )
                if (!searching) {
                    Button(
                        text = "Add Your First Patient",
                        variant = ButtonVariant.Primary,
                        onClick = onAddPatient
                    )
                }
            }
        }
    }
}