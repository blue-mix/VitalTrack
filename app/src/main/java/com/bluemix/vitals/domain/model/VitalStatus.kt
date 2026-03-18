package com.bluemix.vitals.domain.model

data class VitalStatus(
    val temperatureStatus: AlertSeverity,
    val pulseStatus: AlertSeverity,
    val respiratoryRateStatus: AlertSeverity,
    val spo2Status: AlertSeverity,
    val systolicStatus: AlertSeverity,
    val diastolicStatus: AlertSeverity,
) {
    /**
     * The overall status is the "worst" status among all vitals.
     * Hierarchy: CRITICAL > WARNING > NORMAL
     */
    val overallStatus: AlertSeverity
        get() {
            val statuses = listOf(
                temperatureStatus,
                pulseStatus,
                respiratoryRateStatus,
                spo2Status,
                systolicStatus,
                diastolicStatus
            )

            return when {
                statuses.any { it == AlertSeverity.CRITICAL } -> AlertSeverity.CRITICAL
                statuses.any { it == AlertSeverity.WARNING } -> AlertSeverity.WARNING
                else -> AlertSeverity.NORMAL
            }
        }
}