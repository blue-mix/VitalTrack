package com.bluemix.vitals.domain.usecase.vitals

import com.bluemix.vitals.domain.repository.VitalRecordRepository

/**
 * Use Case: Delete a vital record
 *
 * Business logic:
 * 1. Validate record ID
 * 2. Delete the record from repository
 */
class DeleteVitalRecordUseCase(
    private val vitalRecordRepository: VitalRecordRepository
) {
    /**
     * Execute the use case
     *
     * @param recordId ID of the vital record to delete
     * @return Result with success or error
     */
    suspend operator fun invoke(recordId: Long): Result<Unit> {
        if (recordId <= 0) {
            return Result.failure(IllegalArgumentException("Invalid record ID"))
        }

        return vitalRecordRepository.deleteVitalRecord(recordId)
    }

    /**
     * Delete all vital records for a patient
     *
     * @param patientId The patient's ID
     * @return Result with success or error
     */
    suspend fun deleteAllForPatient(patientId: Long): Result<Unit> {
        if (patientId <= 0) {
            return Result.failure(IllegalArgumentException("Invalid patient ID"))
        }

        return vitalRecordRepository.deleteAllVitalRecordsForPatient(patientId)
    }
}