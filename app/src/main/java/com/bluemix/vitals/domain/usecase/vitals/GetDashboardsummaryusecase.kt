package com.bluemix.vitals.domain.usecase.vitals

import com.bluemix.vitals.domain.model.DashboardSummary
import com.bluemix.vitals.domain.repository.VitalRecordRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case: Get dashboard summary for a patient
 *
 * Business logic:
 * - Retrieve patient information
 * - Get latest vital record
 * - Get best and worst readings of the day
 * - Combine into dashboard summary
 */
class GetDashboardSummaryUseCase(
    private val vitalRecordRepository: VitalRecordRepository
) {
    /**
     * Execute the use case
     *
     * @param patientId The patient's ID
     * @return Flow of dashboard summary with latest, best, and worst readings
     */
    operator fun invoke(patientId: Long): Flow<DashboardSummary?> {
        return vitalRecordRepository.getDashboardSummary(patientId)
    }
}