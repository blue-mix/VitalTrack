package com.bluemix.vitals.presentation.dashboard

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bluemix.vitals.domain.model.DashboardSummary
import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.presentation.patient.ui.StatusBadge
import com.bluemix.vitals.presentation.patient.ui.VitalRecordCard
import org.koin.androidx.compose.koinViewModel
import ui.AppTheme
import ui.components.Button
import ui.components.ButtonVariant
import ui.components.HorizontalDivider
import ui.components.Scaffold
import ui.components.Text
import ui.components.card.Card
import ui.components.card.CardDefaults
import ui.components.card.OutlinedCard
import ui.components.progressindicators.CircularProgressIndicator
import ui.components.topbar.TopBar

@Composable
private fun CriticalAlertBanner(criticalCount: Int, warningCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(AppTheme.colors.error.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = AppTheme.colors.error,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    "Immediate Attention Required",
                    style = AppTheme.typography.h3,
                    color = AppTheme.colors.error
                )
                val detail = buildString {
                    if (criticalCount > 0) append("$criticalCount critical")
                    if (criticalCount > 0 && warningCount > 0) append(", ")
                    if (warningCount > 0) append("$warningCount warning")
                    append(" vital(s) detected")
                }
                Text(
                    detail,
                    style = AppTheme.typography.body2,
                    color = AppTheme.colors.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun EmptyReadingCard(message: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                message,
                color = AppTheme.colors.onSurface.copy(alpha = 0.4f),
                style = AppTheme.typography.body2
            )
        }
    }
}

@Composable
fun DashboardScreen(
    patientId: Long,
    onAddVitals: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel()
) {
    LaunchedEffect(patientId) {
        viewModel.selectPatient(patientId)
    }

    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopBar {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("Dashboard", style = AppTheme.typography.h2)
                    summary?.patient?.let {
                        Text(
                            it.name.uppercase(),
                            style = AppTheme.typography.label2,
                            color = AppTheme.colors.textSecondary,
                            modifier = Modifier.padding(top = 2.dp)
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
                    Text("ADD VITALS", style = AppTheme.typography.button)
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val data = summary
        if (data == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No data available",
                    color = AppTheme.colors.onSurface.copy(alpha = 0.4f)
                )
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (data.needsAttention) {
                item {
                    CriticalAlertBanner(
                        criticalCount = data.criticalCount,
                        warningCount = data.warningCount
                    )
                }
            }

            item { OverviewCard(summary = data) }

            item {
                DashboardSection(title = "Latest Reading") {
                    data.latestReading?.let { record ->
                        VitalRecordCard(record = record)
                    } ?: EmptyReadingCard("No readings yet")
                }
            }

            item {
                if (data.hasReadingsToday) {
                    DashboardSection(title = "Daily Peak & Dip") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                CompactReadingCard(
                                    title = "Best Today",
                                    icon = "✅",
                                    record = data.bestReadingOfDay!!
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                CompactReadingCard(
                                    title = "Worst Today",
                                    icon = "⚠️",
                                    record = data.worstReadingOfDay!!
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
private fun OverviewCard(summary: DashboardSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(AppTheme.colors.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overall Status", style = AppTheme.typography.h3)
                summary.overallStatus?.let { StatusBadge(it) }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = AppTheme.colors.outline)
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OverviewStat(
                    label = "CRITICAL",
                    value = summary.criticalCount.toString(),
                    color = AppTheme.colors.error
                )
                OverviewStat(
                    label = "WARNING",
                    value = summary.warningCount.toString(),
                    color = AppTheme.colors.textSecondary
                )
                OverviewStat(
                    label = "TREND",
                    value = if (summary.needsAttention) "Alert" else "Stable",
                    color = if (summary.needsAttention) AppTheme.colors.error else AppTheme.colors.success
                )
            }
        }
    }
}

@Composable
private fun OverviewStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text(value, style = AppTheme.typography.h1, color = color)
        Text(
            label,
            style = AppTheme.typography.label3,
            color = AppTheme.colors.textSecondary
        )
    }
}

@Composable
private fun CompactReadingCard(title: String, icon: String, record: VitalRecord) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(AppTheme.colors.background) // Contrast against background
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, modifier = Modifier.padding(end = 4.dp))
                Text(
                    title,
                    style = AppTheme.typography.label2,
                    color = AppTheme.colors.textSecondary
                )
            }
            Spacer(Modifier.height(8.dp))

            val textStyle = AppTheme.typography.body3
            Text("Temp: ${record.temperature}°F", style = textStyle)
            Text("Pulse: ${record.pulse} bpm", style = textStyle)
            Text("SpO₂: ${record.spo2}%", style = textStyle)
            Text(
                "BP: ${record.bloodPressure.systolic}/${record.bloodPressure.diastolic}",
                style = textStyle
            )
        }
    }
}

@Composable
private fun DashboardSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            title,
            style = AppTheme.typography.label1,
            color = AppTheme.colors.textSecondary
        )
        content()
    }
}