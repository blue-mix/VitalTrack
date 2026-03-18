package com.bluemix.vitals.domain.usecase.vitals

import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.domain.repository.VitalRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Use Case: Get vital records
 *
 * Provides different ways to retrieve vital record data:
 * - All records for a patient
 * - Latest record
 * - Today's records
 * - Records by date or date range
 */
class GetVitalRecordsUseCase(
    private val vitalRecordRepository: VitalRecordRepository
) {
    /**
     * Get all vital records for a patient (newest first)
     */
    fun getVitalRecordsByPatient(patientId: Long): Flow<List<VitalRecord>> {
        return vitalRecordRepository.getVitalRecordsByPatient(patientId)
    }

    /**
     * Get the latest (most recent) vital record for a patient
     */
    fun getLatestVitalRecord(patientId: Long): Flow<VitalRecord?> {
        return vitalRecordRepository.getLatestVitalRecord(patientId)
    }

    /**
     * Get today's vital records for a patient
     */
    fun getTodayVitalRecords(patientId: Long): Flow<List<VitalRecord>> {
        return vitalRecordRepository.getTodayVitalRecords(patientId)
    }

    /**
     * Get vital records for a specific date
     */
    fun getVitalRecordsByDate(patientId: Long, date: LocalDate): Flow<List<VitalRecord>> {
        return vitalRecordRepository.getVitalRecordsByDate(patientId, date)
    }

    /**
     * Get vital records for today
     */
    fun getVitalRecordsForToday(patientId: Long): Flow<List<VitalRecord>> {
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        return getVitalRecordsByDate(patientId, today)
    }

    /**
     * Get vital records for this week
     */
    fun getVitalRecordsThisWeek(patientId: Long): Flow<List<VitalRecord>> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val today = now.date

        // Get start of week (assuming Monday)
        val dayOfWeek = today.dayOfWeek.ordinal // 0 = Monday
        val startOfWeek = today.minusDays(dayOfWeek)

        return vitalRecordRepository.getVitalRecordsByDateRange(
            patientId = patientId,
            startDate = startOfWeek,
            endDate = today
        )
    }

    /**
     * Get vital records for a date range
     */
    fun getVitalRecordsByDateRange(
        patientId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<VitalRecord>> {
        return vitalRecordRepository.getVitalRecordsByDateRange(
            patientId = patientId,
            startDate = startDate,
            endDate = endDate
        )
    }

    /**
     * Get vital record by ID
     */
    fun getVitalRecordById(recordId: Long): Flow<VitalRecord?> {
        return vitalRecordRepository.getVitalRecordById(recordId)
    }

    /**
     * Get count of vital records for a patient
     */
    suspend fun getVitalRecordCount(patientId: Long): Int {
        return vitalRecordRepository.getVitalRecordCount(patientId)
    }

    /**
     * Get count of today's vital records
     */
    suspend fun getTodayVitalRecordCount(patientId: Long): Int {
        return vitalRecordRepository.getTodayVitalRecordCount(patientId)
    }
}

/**
 * Extension function to subtract days from LocalDate
 */
private fun LocalDate.minusDays(days: Int): LocalDate {
    return LocalDate(
        year = this.year,
        monthNumber = this.monthNumber,
        dayOfMonth = this.dayOfMonth
    ).let { date ->
        // Simple implementation - for production use kotlinx-datetime properly
        var result = date
        repeat(days) {
            result = LocalDate(
                year = if (result.dayOfMonth == 1 && result.monthNumber == 1) result.year - 1 else result.year,
                monthNumber = if (result.dayOfMonth == 1) {
                    if (result.monthNumber == 1) 12 else result.monthNumber - 1
                } else result.monthNumber,
                dayOfMonth = if (result.dayOfMonth == 1) {
                    when (result.monthNumber) {
                        2 -> if (result.year % 4 == 0) 29 else 28
                        4, 6, 9, 11 -> 30
                        else -> 31
                    }
                } else result.dayOfMonth - 1
            )
        }
        result
    }
}