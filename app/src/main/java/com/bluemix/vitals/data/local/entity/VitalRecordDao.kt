package com.bluemix.vitals.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bluemix.vitals.domain.model.AlertSeverity
import com.bluemix.vitals.domain.model.BloodPressure
import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.domain.model.VitalStatus
import kotlinx.datetime.LocalDateTime

/**
 * Room Entity for Vital Records table
 *
 * Stores vital sign measurements with alert statuses for each vital
 * Has a foreign key relationship with PatientEntity (CASCADE delete)
 */
@Entity(
    tableName = "vital_records",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["patientId"]),
        Index(value = ["timestamp"])
    ]
)
data class VitalRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val timestamp: String,  // Store as ISO-8601 String for Room compatibility

    // Vital measurements
    val temperature: Double,      // °F
    val pulse: Int,              // bpm
    val respiratoryRate: Int,    // breaths/min
    val spo2: Int,              // %
    val systolic: Int,          // mmHg
    val diastolic: Int,         // mmHg

    // Alert statuses for each vital (stored as strings: NORMAL/WARNING/CRITICAL)
    val temperatureStatus: String,
    val pulseStatus: String,
    val respiratoryRateStatus: String,
    val spo2Status: String,
    val systolicStatus: String,
    val diastolicStatus: String
)

// Extension functions for mapping between Entity and Domain models

/**
 * Convert VitalRecordEntity to Domain VitalRecord model
 */
fun VitalRecordEntity.toDomain(): VitalRecord {
    return VitalRecord(
        id = id,
        patientId = patientId,
        timestamp = LocalDateTime.parse(timestamp),
        temperature = temperature,
        pulse = pulse,
        respiratoryRate = respiratoryRate,
        spo2 = spo2,
        bloodPressure = BloodPressure(
            systolic = systolic,
            diastolic = diastolic
        ),
        vitalStatus = VitalStatus(
            temperatureStatus = AlertSeverity.valueOf(temperatureStatus),
            pulseStatus = AlertSeverity.valueOf(pulseStatus),
            respiratoryRateStatus = AlertSeverity.valueOf(respiratoryRateStatus),
            spo2Status = AlertSeverity.valueOf(spo2Status),
            systolicStatus = AlertSeverity.valueOf(systolicStatus),
            diastolicStatus = AlertSeverity.valueOf(diastolicStatus)
        )
    )
}

/**
 * Convert Domain VitalRecord model to VitalRecordEntity
 */
fun VitalRecord.toEntity(): VitalRecordEntity {
    return VitalRecordEntity(
        id = id,
        patientId = patientId,
        timestamp = timestamp.toString(),
        temperature = temperature,
        pulse = pulse,
        respiratoryRate = respiratoryRate,
        spo2 = spo2,
        systolic = bloodPressure.systolic,
        diastolic = bloodPressure.diastolic,
        temperatureStatus = vitalStatus.temperatureStatus.name,
        pulseStatus = vitalStatus.pulseStatus.name,
        respiratoryRateStatus = vitalStatus.respiratoryRateStatus.name,
        spo2Status = vitalStatus.spo2Status.name,
        systolicStatus = vitalStatus.systolicStatus.name,
        diastolicStatus = vitalStatus.diastolicStatus.name
    )
}