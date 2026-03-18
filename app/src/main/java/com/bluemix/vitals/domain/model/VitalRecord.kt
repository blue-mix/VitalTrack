package com.bluemix.vitals.domain.model

import kotlinx.datetime.LocalDateTime

data class VitalRecord(
    val id: Long,
    val patientId: Long,
    val timestamp: LocalDateTime,
    val temperature: Double,
    val pulse: Int,
    val respiratoryRate: Int,
    val spo2: Int,
    val bloodPressure: BloodPressure,
    val vitalStatus: VitalStatus
)