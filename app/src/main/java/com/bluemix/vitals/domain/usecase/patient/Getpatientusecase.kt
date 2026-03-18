package com.bluemix.vitals.domain.usecase.patient

import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case: Get patients
 *
 * Provides different ways to retrieve patient data:
 * - All patients
 * - Search by query
 * - Single patient by ID
 */
class GetPatientsUseCase(
    private val patientRepository: PatientRepository
) {
    /**
     * Get all patients
     * @return Flow of all patients sorted by name
     */
    fun getAllPatients(): Flow<List<Patient>> {
        return patientRepository.getAllPatients()
    }

    /**
     * Search patients by name or UHID
     * @param query Search term
     * @return Flow of matching patients
     */
    fun searchPatients(query: String): Flow<List<Patient>> {
        val trimmedQuery = query.trim()
        return if (trimmedQuery.isEmpty()) {
            getAllPatients()
        } else {
            patientRepository.searchPatients(trimmedQuery)
        }
    }

    /**
     * Get a specific patient by ID
     * @param patientId The patient's ID
     * @return Flow of patient or null
     */
    fun getPatientById(patientId: Long): Flow<Patient?> {
        return patientRepository.getPatientById(patientId)
    }

    /**
     * Get patient count
     * @return Total number of patients
     */
    suspend fun getPatientCount(): Int {
        return patientRepository.getPatientCount()
    }
}