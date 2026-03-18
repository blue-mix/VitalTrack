//package com.bluemix.vitals.domain.repository
//
//import com.bluemix.vitals.domain.model.Patient
//import kotlinx.coroutines.flow.Flow
//
///**
// * Repository interface for Patient operations
// *
// * Defines the contract for patient data operations.
// * Implementation is in the data layer.
// */
//interface PatientRepository {
//
//    /**
//     * Get all patients as a Flow (reactive)
//     * @return Flow of patient list
//     */
//    fun getAllPatients(): Flow<List<Patient>>
//
//    /**
//     * Get a specific patient by ID
//     * @param patientId The patient's ID
//     * @return Flow of patient or null
//     */
//    fun getPatientById(patientId: Long): Flow<Patient?>
//
//    /**
//     * Get a patient by UHID
//     * @param uhid The patient's UHID
//     * @return Patient or null
//     */
//    suspend fun getPatientByUhid(uhid: String): Patient?
//
//    /**
//     * Get a patient by UUID
//     * @param uuid The patient's UUID
//     * @return Patient or null
//     */
//    suspend fun getPatientByUuid(uuid: String): Patient?
//
//    /**
//     * Search patients by name or UHID
//     * @param query Search term
//     * @return Flow of matching patients
//     */
//    fun searchPatients(query: String): Flow<List<Patient>>
//
//    /**
//     * Add a new patient
//     * @param patient The patient to add
//     * @return Result with patient ID or error
//     */
//    suspend fun addPatient(patient: Patient): Result<Long>
//
//    /**
//     * Update an existing patient
//     * @param patient The patient with updated information
//     * @return Result with success or error
//     */
//    suspend fun updatePatient(patient: Patient): Result<Unit>
//
//    /**
//     * Delete a patient
//     * @param patientId The ID of patient to delete
//     * @return Result with success or error
//     */
//    suspend fun deletePatient(patientId: Long): Result<Unit>
//
//    /**
//     * Get total patient count
//     * @return Number of patients
//     */
//    suspend fun getPatientCount(): Int
//
//    /**
//     * Check if UHID already exists
//     * @param uhid The UHID to check
//     * @return true if exists
//     */
//    suspend fun uhidExists(uhid: String): Boolean
//
//    /**
//     * Check if UUID already exists
//     * @param uuid The UUID to check
//     * @return true if exists
//     */
//    suspend fun uuidExists(uuid: String): Boolean
//}

package com.bluemix.vitals.domain.repository

import com.bluemix.vitals.domain.model.Patient
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for Patient operations
 */
interface PatientRepository {

    // ========== QUERIES ==========

    /**
     * Get all patients
     * @return Flow of patient list
     */
    fun getAllPatients(): Flow<List<Patient>>

    /**
     * Get a specific patient by ID
     * @param patientId The patient's database ID
     * @return Flow of patient or null if not found
     */
    fun getPatientById(patientId: Long): Flow<Patient?>

    /**
     * Get a patient by UHID (synchronous for validation)
     * @param uhid The patient's UHID
     * @return Patient or null if not found
     */
    suspend fun getPatientByUhid(uhid: String): Patient?

    /**
     * Get a patient by UUID (synchronous for validation)
     * @param uuid The patient's UUID
     * @return Patient or null if not found
     */
    suspend fun getPatientByUuid(uuid: String): Patient?

    /**
     * Search patients by name or UHID
     * @param query The search term
     * @return Flow of matching patients
     */
    fun searchPatients(query: String): Flow<List<Patient>>

    // ========== COMMANDS ==========

    /**
     * Add a new patient
     * @param patient The patient to add
     * @return Result with patient ID or error
     */
    suspend fun addPatient(patient: Patient): Result<Long>

    /**
     * Update an existing patient
     * @param patient The patient with updated values
     * @return Result with success or error
     */
    suspend fun updatePatient(patient: Patient): Result<Unit>

    /**
     * Delete a patient by ID
     * @param patientId The ID of the patient to delete
     * @return Result with success or error
     */
    suspend fun deletePatient(patientId: Long): Result<Unit>

    // ========== UTILITIES ==========

    /**
     * Get the total count of patients
     * @return Number of patients in the database
     */
    suspend fun getPatientCount(): Int

    /**
     * Check if a UHID already exists
     * @param uhid The UHID to check
     * @return True if exists, false otherwise
     */
    suspend fun uhidExists(uhid: String): Boolean

    /**
     * Check if a UUID already exists
     * @param uuid The UUID to check
     * @return True if exists, false otherwise
     */
    suspend fun uuidExists(uuid: String): Boolean

    /**
     * Generate the next available UHID
     * @return Next UHID in format P000001, P000002, etc.
     */
    suspend fun generateNextUhid(): String
}