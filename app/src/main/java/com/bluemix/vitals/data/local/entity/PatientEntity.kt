package com.bluemix.vitals.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bluemix.vitals.domain.model.Gender
import com.bluemix.vitals.domain.model.Patient

/**
 * Room Entity for Patient table
 *
 * Stores patient information with unique constraints on UHID and UUID
 */
@Entity(
    tableName = "patients",
    indices = [
        Index(value = ["uhid"], unique = true),
        Index(value = ["uuid"], unique = true)
    ]
)
data class PatientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uhid: String,
    val uuid: String,
    val name: String,
    val gender: String,  // Store as String for Room compatibility (MALE/FEMALE)
    val age: Int,
    val mobile: String?
)

// Extension functions for mapping between Entity and Domain models

/**
 * Convert PatientEntity to Domain Patient model
 */
fun PatientEntity.toDomain(): Patient {
    return Patient(
        id = id,
        uhid = uhid,
        uuid = uuid,
        name = name,
        gender = Gender.valueOf(gender),
        age = age,
        mobile = mobile
    )
}

/**
 * Convert Domain Patient model to PatientEntity
 */
fun Patient.toEntity(): PatientEntity {
    return PatientEntity(
        id = id,
        uhid = uhid,
        uuid = uuid,
        name = name,
        gender = gender.name,
        age = age,
        mobile = mobile
    )
}