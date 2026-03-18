package com.bluemix.vitals.domain.usecase.patient

import com.bluemix.vitals.domain.repository.PatientRepository
import com.bluemix.vitals.domain.repository.VitalRecordRepository

/**
 * Use Case: Delete a patient
 *
 * Business logic:
 * 1. Validate patient ID
 * 2. Check if patient has vital records (optional warning)
 * 3. Delete patient (cascade deletes all vital records)
 */
class DeletePatientUseCase(
    private val patientRepository: PatientRepository,
    private val vitalRecordRepository: VitalRecordRepository
) {
    /**
     * Execute the use case
     *
     * @param patientId ID of the patient to delete
     * @param confirmDeletion If true, proceeds even with records (default: false)
     * @return Result with success or error (or warning if records exist and not confirmed)
     */
    suspend operator fun invoke(
        patientId: Long,
        confirmDeletion: Boolean = false
    ): Result<Unit> {
        // Validate patient ID
        if (patientId <= 0) {
            return Result.failure(IllegalArgumentException("Invalid patient ID"))
        }

        // Check if patient has vital records
        if (!confirmDeletion) {
            val recordCount = vitalRecordRepository.getVitalRecordCount(patientId)
            if (recordCount > 0) {
                return Result.failure(
                    DeletionRequiresConfirmationException(
                        "Patient has $recordCount vital record(s). " +
                                "Deleting will remove all records. Please confirm."
                    )
                )
            }
        }

        // Delete patient (cascade deletes all vital records)
        return patientRepository.deletePatient(patientId)
    }

    /**
     * Get vital record count for a patient (for UI to show warning)
     */
    suspend fun getVitalRecordCount(patientId: Long): Int {
        return vitalRecordRepository.getVitalRecordCount(patientId)
    }
}

/**
 * Exception thrown when deletion requires user confirmation
 */
class DeletionRequiresConfirmationException(message: String) : Exception(message)