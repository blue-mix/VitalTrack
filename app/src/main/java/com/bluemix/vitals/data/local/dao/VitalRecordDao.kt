package com.bluemix.vitals.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bluemix.vitals.data.local.entity.VitalRecordEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Vital Record operations
 *
 * Provides methods to interact with the vital_records table
 */
@Dao
interface VitalRecordDao {

    /**
     * Get all vital records for a patient, ordered by timestamp (newest first)
     * @param patientId The patient's database ID
     * @return Flow of vital records that updates when data changes
     */
    @Query("SELECT * FROM vital_records WHERE patientId = :patientId ORDER BY timestamp DESC")
    fun getVitalRecordsByPatient(patientId: Long): Flow<List<VitalRecordEntity>>

    /**
     * Get a specific vital record by ID
     * @param recordId The record's database ID
     * @return Flow of vital record or null if not found
     */
    @Query("SELECT * FROM vital_records WHERE id = :recordId")
    fun getVitalRecordById(recordId: Long): Flow<VitalRecordEntity?>

    /**
     * Get the latest (most recent) vital record for a patient
     * @param patientId The patient's database ID
     * @return Flow of latest vital record or null if none exist
     */
    @Query(
        """
        SELECT * FROM vital_records 
        WHERE patientId = :patientId 
        ORDER BY timestamp DESC 
        LIMIT 1
    """
    )
    fun getLatestVitalRecord(patientId: Long): Flow<VitalRecordEntity?>

    /**
     * Get all vital records for a patient on a specific date
     * @param patientId The patient's database ID
     * @param date The date in ISO format (YYYY-MM-DD)
     * @return Flow of vital records for that date
     */
    @Query(
        """
        SELECT * FROM vital_records 
        WHERE patientId = :patientId 
        AND DATE(timestamp) = DATE(:date)
        ORDER BY timestamp DESC
    """
    )
    fun getVitalRecordsByDate(patientId: Long, date: String): Flow<List<VitalRecordEntity>>

    /**
     * Get vital records within a date range
     * @param patientId The patient's database ID
     * @param startDate Start of range (ISO format)
     * @param endDate End of range (ISO format)
     * @return Flow of vital records in the range
     */
    @Query(
        """
        SELECT * FROM vital_records 
        WHERE patientId = :patientId 
        AND timestamp >= :startDate 
        AND timestamp <= :endDate
        ORDER BY timestamp DESC
    """
    )
    fun getVitalRecordsByDateRange(
        patientId: Long,
        startDate: String,
        endDate: String
    ): Flow<List<VitalRecordEntity>>

    /**
     * Get today's vital records for a patient
     * Uses SQLite's DATE('now') function
     * @param patientId The patient's database ID
     * @return Flow of today's vital records
     */
    @Query(
        """
        SELECT * FROM vital_records 
        WHERE patientId = :patientId 
        AND DATE(timestamp) = DATE('now')
        ORDER BY timestamp DESC
    """
    )
    fun getTodayVitalRecords(patientId: Long): Flow<List<VitalRecordEntity>>

    /**
     * Insert a new vital record
     * @param record The vital record entity to insert
     * @return The ID of the inserted record
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalRecord(record: VitalRecordEntity): Long

    /**
     * Insert multiple vital records
     * @param records List of vital record entities to insert
     * @return List of IDs of the inserted records
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalRecords(records: List<VitalRecordEntity>): List<Long>

    /**
     * Update an existing vital record
     * @param record The vital record entity with updated values
     */
    @Update
    suspend fun updateVitalRecord(record: VitalRecordEntity)

    /**
     * Delete a vital record
     * @param record The vital record entity to delete
     */
    @Delete
    suspend fun deleteVitalRecord(record: VitalRecordEntity)

    /**
     * Delete a vital record by ID
     * @param recordId The ID of the record to delete
     */
    @Query("DELETE FROM vital_records WHERE id = :recordId")
    suspend fun deleteVitalRecordById(recordId: Long)

    /**
     * Delete all vital records for a specific patient
     * @param patientId The patient's database ID
     */
    @Query("DELETE FROM vital_records WHERE patientId = :patientId")
    suspend fun deleteAllVitalRecordsForPatient(patientId: Long)

    /**
     * Get the count of vital records for a patient
     * @param patientId The patient's database ID
     * @return Number of vital records
     */
    @Query("SELECT COUNT(*) FROM vital_records WHERE patientId = :patientId")
    suspend fun getVitalRecordCount(patientId: Long): Int

    /**
     * Get the count of today's vital records for a patient
     * @param patientId The patient's database ID
     * @return Number of today's vital records
     */
    @Query(
        """
        SELECT COUNT(*) FROM vital_records 
        WHERE patientId = :patientId 
        AND DATE(timestamp) = DATE('now')
    """
    )
    suspend fun getTodayVitalRecordCount(patientId: Long): Int

    /**
     * Delete old vital records older than a specified date
     * Useful for data cleanup
     * @param beforeDate ISO format date string
     */
    @Query("DELETE FROM vital_records WHERE timestamp < :beforeDate")
    suspend fun deleteRecordsOlderThan(beforeDate: String)
}