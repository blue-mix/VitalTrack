package com.bluemix.vitals.presentation.patient.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bluemix.vitals.domain.model.AlertSeverity
import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.presentation.patient.vm.PatientDetailViewModel
import com.bluemix.vitals.presentation.patient.vm.VitalHistoryTab
import kotlinx.datetime.LocalDateTime
import org.koin.androidx.compose.koinViewModel
import ui.AppTheme
import ui.components.Badge
import ui.components.Button
import ui.components.ButtonVariant
import ui.components.HorizontalDivider
import ui.components.IconButton
import ui.components.IconButtonVariant
import ui.components.Scaffold
import ui.components.Text
import ui.components.card.Card
import ui.components.card.CardDefaults
import ui.components.topbar.TopBar
import ui.components.topbar.TopBarDefaults

@Composable
fun StatusBadge(status: AlertSeverity) {
    val (label, color) = when (status) {
        AlertSeverity.NORMAL -> "Normal" to AppTheme.colors.primary
        AlertSeverity.WARNING -> "Warning" to AppTheme.colors.secondary
        AlertSeverity.CRITICAL -> "Critical" to AppTheme.colors.error
    }
    Badge(
        content = { Text(label) },
        containerColor = color.copy(alpha = 0.12f),
        contentColor = color
    )
}

@Composable
private fun PatientInfoItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = AppTheme.typography.h3)
        Text(
            text = label,
            style = AppTheme.typography.body3,
            color = AppTheme.colors.onSurface.copy(alpha = 0.6f)
        )
    }
}

/** Returns the more severe of two AlertSeverity values */
fun severityMax(a: AlertSeverity, b: AlertSeverity): AlertSeverity =
    if (a.ordinal >= b.ordinal) a else b

fun LocalDateTime.formatDateTime(): String {
    val month = monthNumber.toString().padStart(2, '0')
    val day = dayOfMonth.toString().padStart(2, '0')
    val hr = hour.toString().padStart(2, '0')
    val min = minute.toString().padStart(2, '0')
    return "$day/$month/$year  $hr:$min"
}

@Composable
fun PatientDetailScreen(
    patientId: Long,
    onNavigateBack: () -> Unit,
    onAddVitals: () -> Unit,
    onEditPatient: () -> Unit,
    onViewDashboard: () -> Unit,
    viewModel: PatientDetailViewModel = koinViewModel()
) {
    LaunchedEffect(patientId) {
        viewModel.loadPatient(patientId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val patient by remember { viewModel.getPatient(patientId) }.collectAsStateWithLifecycle()
    val vitalRecords by remember(uiState.selectedTab) {
        viewModel.getVitalRecords(patientId)
    }.collectAsStateWithLifecycle()


    Scaffold(
        topBar = {
            TopBar(
                colors = TopBarDefaults.topBarColors(
                    containerColor = AppTheme.colors.background,
                    scrolledContainerColor = AppTheme.colors.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack, variant = IconButtonVariant.Ghost) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = AppTheme.colors.text
                        )
                    }

                    Text(
                        text = "Patient Profile",
                        style = AppTheme.typography.h3,
                        modifier = Modifier.padding(start = 8.dp)
                    )

                    Spacer(Modifier.weight(1f))

                    IconButton(onClick = onEditPatient, variant = IconButtonVariant.Ghost) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = AppTheme.colors.text
                        )
                    }
                    IconButton(onClick = onViewDashboard, variant = IconButtonVariant.Ghost) {
                        Icon(
                            Icons.Default.Dashboard,
                            contentDescription = "Dashboard",
                            tint = AppTheme.colors.text
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            Button(
                variant = ButtonVariant.Primary,
                onClick = onAddVitals
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("RECORD VITALS", style = AppTheme.typography.button)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            patient?.let { p ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(AppTheme.colors.surface)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.name, style = AppTheme.typography.h2)
                                    Text(
                                        "ID: ${p.uhid}",
                                        style = AppTheme.typography.label2,
                                        color = AppTheme.colors.textSecondary
                                    )
                                }
                                // Quick Status - Using tertiary (Blue) for non-alert info
                                p.mobile?.let {
                                    Icon(
                                        Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = AppTheme.colors.tertiary
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = AppTheme.colors.outline)
                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PatientInfoItem("AGE", "${p.age} Yrs")
                                PatientInfoItem("GENDER", p.gender.name.take(1))
                                PatientInfoItem("GROUP", p.ageGroup.name)
                            }
                        }
                    }
                }
            }

            // Timeline Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Clinical History", style = AppTheme.typography.label1)
                    // Tabs as Filter Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VitalHistoryTab.entries.forEach { tab ->
                            FilterChip(
                                label = tab.label,
                                isSelected = uiState.selectedTab == tab,
                                onClick = { viewModel.onTabSelected(tab) }
                            )
                        }
                    }
                }
            }

            if (vitalRecords.isEmpty()) {

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "No vital records for this period",
                                color = AppTheme.colors.onSurface.copy(alpha = 0.4f),
                                style = AppTheme.typography.body2
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                text = "Record Vitals",
                                variant = ButtonVariant.PrimaryOutlined,
                                onClick = onAddVitals
                            )
                        }
                    }
                }
            } else {
                items(vitalRecords, key = { it.id }) { record ->
                    VitalRecordCard(record = record)
                }
            }
        }
    }
}

@Composable
fun VitalRecordCard(record: VitalRecord) {
    val status = record.vitalStatus.overallStatus

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(AppTheme.colors.background) // White card on Gray background
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Timestamp as a subtle label
                Text(
                    text = record.timestamp.formatDateTime(),
                    style = AppTheme.typography.label3,
                    color = AppTheme.colors.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = status)
            }

            Spacer(Modifier.height(16.dp))

            // Grid of Vitals for better scannability
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                VitalItem("TEMP", "${record.temperature}°F", record.vitalStatus.temperatureStatus)
                VitalItem("PULSE", "${record.pulse}", record.vitalStatus.pulseStatus)
                VitalItem("SPO₂", "${record.spo2}%", record.vitalStatus.spo2Status)
                VitalItem(
                    "BP",
                    "${record.bloodPressure.systolic}/${record.bloodPressure.diastolic}",
                    severityMax(
                        record.vitalStatus.systolicStatus,
                        record.vitalStatus.diastolicStatus
                    )
                )
            }

        }
        HorizontalDivider(thickness = 2.dp)
    }
}

@Composable
private fun VitalItem(label: String, value: String, status: AlertSeverity) {
    val valueColor = when (status) {
        AlertSeverity.CRITICAL -> AppTheme.colors.error
        AlertSeverity.WARNING -> AppTheme.colors.secondary
        AlertSeverity.NORMAL -> AppTheme.colors.text
    }
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = value, style = AppTheme.typography.h4, color = valueColor)
        Text(
            text = label,
            style = AppTheme.typography.label3,
            color = AppTheme.colors.textSecondary
        )
    }
}

@Composable
private fun FilterChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        variant = if (isSelected) ButtonVariant.Primary else ButtonVariant.PrimaryOutlined,
        onClick = onClick,
        modifier = Modifier.height(32.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Text(label, style = AppTheme.typography.label3)
    }
}