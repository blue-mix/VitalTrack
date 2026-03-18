package com.bluemix.vitals.domain.model

/**
 * Dashboard summary for a patient showing latest, best, and worst readings of the day
 *
 * This model is used to display key vital information on the dashboard:
 * - Latest Reading: Most recent vital record
 * - Best Reading: Record with lowest overall severity (most NORMAL statuses)
 * - Worst Reading: Record with highest overall severity (most CRITICAL statuses)
 */
data class DashboardSummary(
    val patient: Patient,
    val latestReading: VitalRecord?,
    val bestReadingOfDay: VitalRecord?,
    val worstReadingOfDay: VitalRecord?
) {
    /**
     * Check if there are any readings available
     */
    val hasReadings: Boolean
        get() = latestReading != null

    /**
     * Check if there are any readings today
     */
    val hasReadingsToday: Boolean
        get() = bestReadingOfDay != null || worstReadingOfDay != null

    /**
     * Get overall status based on latest reading
     */
    val overallStatus: AlertSeverity?
        get() = latestReading?.vitalStatus?.overallStatus

    /**
     * Count of CRITICAL vitals in latest reading
     */
    val criticalCount: Int
        get() = latestReading?.vitalStatus?.let { status ->
            listOf(
                status.temperatureStatus,
                status.pulseStatus,
                status.respiratoryRateStatus,
                status.spo2Status,
                status.systolicStatus,
                status.diastolicStatus
            ).count { it == AlertSeverity.CRITICAL }
        } ?: 0

    /**
     * Count of WARNING vitals in latest reading
     */
    val warningCount: Int
        get() = latestReading?.vitalStatus?.let { status ->
            listOf(
                status.temperatureStatus,
                status.pulseStatus,
                status.respiratoryRateStatus,
                status.spo2Status,
                status.systolicStatus,
                status.diastolicStatus
            ).count { it == AlertSeverity.WARNING }
        } ?: 0

    /**
     * Check if immediate attention is needed (any CRITICAL status)
     */
    val needsAttention: Boolean
        get() = criticalCount > 0
}