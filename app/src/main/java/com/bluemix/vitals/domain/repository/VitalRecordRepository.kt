package com.bluemix.vitals.domain.repository

import com.bluemix.vitals.domain.model.DashboardSummary
import com.bluemix.vitals.domain.model.VitalRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/**
 * Repository interface for Vital Record operations
 *
 * Defines the contract for vital record data operations.
 * Implementation is in the data layer.
 */
interface VitalRecordRepository {

    /**
     * Get all vital records for a patient
     * @param patientId The patient's ID
     * @return Flow of vital records (newest first)
     */
    fun getVitalRecordsByPatient(patientId: Long): Flow<List<VitalRecord>>

    /**
     * Get a specific vital record by ID
     * @param recordId The record's ID
     * @return Flow of vital record or null
     */
    fun getVitalRecordById(recordId: Long): Flow<VitalRecord?>

    /**
     * Get the latest (most recent) vital record for a patient
     * @param patientId The patient's ID
     * @return Flow of latest record or null
     */
    fun getLatestVitalRecord(patientId: Long): Flow<VitalRecord?>

    /**
     * Get all vital records for today
     * @param patientId The patient's ID
     * @return Flow of today's vital records
     */
    fun getTodayVitalRecords(patientId: Long): Flow<List<VitalRecord>>

    /**
     * Get vital records for a specific date
     * @param patientId The patient's ID
     * @param date The date to query
     * @return Flow of vital records for that date
     */
    fun getVitalRecordsByDate(patientId: Long, date: LocalDate): Flow<List<VitalRecord>>

    /**
     * Get vital records within a date range
     * @param patientId The patient's ID
     * @param startDate Start of range
     * @param endDate End of range
     * @return Flow of vital records in range
     */
    fun getVitalRecordsByDateRange(
        patientId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<VitalRecord>>

    /**
     * Get dashboard summary for a patient
     * Includes latest, best, and worst readings of the day
     * @param patientId The patient's ID
     * @return Flow of dashboard summary
     */
    fun getDashboardSummary(patientId: Long): Flow<DashboardSummary?>

    /**
     * Add a new vital record
     * @param record The vital record to add
     * @return Result with record ID or error
     */
    suspend fun addVitalRecord(record: VitalRecord): Result<Long>

    /**
     * Add multiple vital records (batch insert)
     * @param records List of vital records to add
     * @return Result with list of IDs or error
     */
    suspend fun addVitalRecords(records: List<VitalRecord>): Result<List<Long>>

    /**
     * Update an existing vital record
     * @param record The record with updated values
     * @return Result with success or error
     */
    suspend fun updateVitalRecord(record: VitalRecord): Result<Unit>

    /**
     * Delete a vital record
     * @param recordId The ID of record to delete
     * @return Result with success or error
     */
    suspend fun deleteVitalRecord(recordId: Long): Result<Unit>

    /**
     * Delete all vital records for a patient
     * @param patientId The patient's ID
     * @return Result with success or error
     */
    suspend fun deleteAllVitalRecordsForPatient(patientId: Long): Result<Unit>

    /**
     * Get count of vital records for a patient
     * @param patientId The patient's ID
     * @return Number of records
     */
    suspend fun getVitalRecordCount(patientId: Long): Int

    /**
     * Get count of today's vital records for a patient
     * @param patientId The patient's ID
     * @return Number of today's records
     */
    suspend fun getTodayVitalRecordCount(patientId: Long): Int
}