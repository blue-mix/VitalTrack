//package com.bluemix.vitals.data.local.dao
//
//import androidx.room.Dao
//import androidx.room.Delete
//import androidx.room.Insert
//import androidx.room.OnConflictStrategy
//import androidx.room.Query
//import androidx.room.Update
//import com.bluemix.vitals.data.local.entity.PatientEntity
//import kotlinx.coroutines.flow.Flow
//
///**
// * Data Access Object for Patient operations
// *
// * Provides methods to interact with the patients table
// */
//@Dao
//interface PatientDao {
//
//    /**
//     * Get all patients ordered by name
//     * @return Flow of patient list that updates when data changes
//     */
//    @Query("SELECT * FROM patients ORDER BY name ASC")
//    fun getAllPatients(): Flow<List<PatientEntity>>
//
//    /**
//     * Get a specific patient by ID
//     * @param patientId The patient's database ID
//     * @return Flow of patient or null if not found
//     */
//    @Query("SELECT * FROM patients WHERE id = :patientId")
//    fun getPatientById(patientId: Long): Flow<PatientEntity?>
//
//    /**
//     * Get a patient by UHID (synchronous for validation)
//     * @param uhid The patient's UHID
//     * @return Patient entity or null if not found
//     */
//    @Query("SELECT * FROM patients WHERE uhid = :uhid")
//    suspend fun getPatientByUhid(uhid: String): PatientEntity?
//
//    /**
//     * Get a patient by UUID (synchronous for validation)
//     * @param uuid The patient's UUID
//     * @return Patient entity or null if not found
//     */
//    @Query("SELECT * FROM patients WHERE uuid = :uuid")
//    suspend fun getPatientByUuid(uuid: String): PatientEntity?
//
//    /**
//     * Insert a new patient
//     * @param patient The patient entity to insert
//     * @return The ID of the inserted patient
//     * @throws SQLiteConstraintException if UHID or UUID already exists
//     */
//    @Insert(onConflict = OnConflictStrategy.ABORT)
//    suspend fun insertPatient(patient: PatientEntity): Long
//
//    /**
//     * Update an existing patient
//     * @param patient The patient entity with updated values
//     */
//    @Update
//    suspend fun updatePatient(patient: PatientEntity)
//
//    /**
//     * Delete a patient
//     * @param patient The patient entity to delete
//     */
//    @Delete
//    suspend fun deletePatient(patient: PatientEntity)
//
//    /**
//     * Delete a patient by ID
//     * @param patientId The ID of the patient to delete
//     */
//    @Query("DELETE FROM patients WHERE id = :patientId")
//    suspend fun deletePatientById(patientId: Long)
//
//    /**
//     * Get the total count of patients
//     * @return Number of patients in the database
//     */
//    @Query("SELECT COUNT(*) FROM patients")
//    suspend fun getPatientCount(): Int
//
//    /**
//     * Search patients by name or UHID
//     * @param searchQuery The search term
//     * @return Flow of matching patients
//     */
//    @Query(
//        """
//        SELECT * FROM patients
//        WHERE name LIKE '%' || :searchQuery || '%'
//        OR uhid LIKE '%' || :searchQuery || '%'
//        ORDER BY name ASC
//    """
//    )
//    fun searchPatients(searchQuery: String): Flow<List<PatientEntity>>
//
//    /**
//     * Check if a UHID already exists
//     * @param uhid The UHID to check
//     * @return True if exists, false otherwise
//     */
//    @Query("SELECT EXISTS(SELECT 1 FROM patients WHERE uhid = :uhid)")
//    suspend fun uhidExists(uhid: String): Boolean
//
//    /**
//     * Check if a UUID already exists
//     * @param uuid The UUID to check
//     * @return True if exists, false otherwise
//     */
//    @Query("SELECT EXISTS(SELECT 1 FROM patients WHERE uuid = :uuid)")
//    suspend fun uuidExists(uuid: String): Boolean
//}

package com.bluemix.vitals.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bluemix.vitals.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Patient operations
 *
 * Provides methods to interact with the patients table
 */
@Dao
interface PatientDao {

    /**
     * Get all patients ordered by name
     * @return Flow of patient list that updates when data changes
     */
    @Query("SELECT * FROM patients ORDER BY name ASC")
    fun getAllPatients(): Flow<List<PatientEntity>>

    /**
     * Get a specific patient by ID
     * @param patientId The patient's database ID
     * @return Flow of patient or null if not found
     */
    @Query("SELECT * FROM patients WHERE id = :patientId")
    fun getPatientById(patientId: Long): Flow<PatientEntity?>

    /**
     * Get a patient by UHID (synchronous for validation)
     * @param uhid The patient's UHID
     * @return Patient entity or null if not found
     */
    @Query("SELECT * FROM patients WHERE uhid = :uhid")
    suspend fun getPatientByUhid(uhid: String): PatientEntity?

    /**
     * Get a patient by UUID (synchronous for validation)
     * @param uuid The patient's UUID
     * @return Patient entity or null if not found
     */
    @Query("SELECT * FROM patients WHERE uuid = :uuid")
    suspend fun getPatientByUuid(uuid: String): PatientEntity?

    /**
     * Insert a new patient
     * @param patient The patient entity to insert
     * @return The ID of the inserted patient
     * @throws SQLiteConstraintException if UHID or UUID already exists
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPatient(patient: PatientEntity): Long

    /**
     * Update an existing patient
     * @param patient The patient entity with updated values
     */
    @Update
    suspend fun updatePatient(patient: PatientEntity)

    /**
     * Delete a patient
     * @param patient The patient entity to delete
     */
    @Delete
    suspend fun deletePatient(patient: PatientEntity)

    /**
     * Delete a patient by ID
     * @param patientId The ID of the patient to delete
     */
    @Query("DELETE FROM patients WHERE id = :patientId")
    suspend fun deletePatientById(patientId: Long)

    /**
     * Get the total count of patients
     * @return Number of patients in the database
     */
    @Query("SELECT COUNT(*) FROM patients")
    suspend fun getPatientCount(): Int

    /**
     * Search patients by name or UHID
     * @param searchQuery The search term
     * @return Flow of matching patients
     */
    @Query(
        """
        SELECT * FROM patients 
        WHERE name LIKE '%' || :searchQuery || '%' 
        OR uhid LIKE '%' || :searchQuery || '%'
        ORDER BY name ASC
    """
    )
    fun searchPatients(searchQuery: String): Flow<List<PatientEntity>>

    /**
     * Check if a UHID already exists
     * @param uhid The UHID to check
     * @return True if exists, false otherwise
     */
    @Query("SELECT EXISTS(SELECT 1 FROM patients WHERE uhid = :uhid)")
    suspend fun uhidExists(uhid: String): Boolean

    /**
     * Check if a UUID already exists
     * @param uuid The UUID to check
     * @return True if exists, false otherwise
     */
    @Query("SELECT EXISTS(SELECT 1 FROM patients WHERE uuid = :uuid)")
    suspend fun uuidExists(uuid: String): Boolean

    /**
     * Get the maximum numeric part of all UHIDs matching pattern P000000
     * Used to generate next UHID: P000001, P000002, etc.
     *
     * Returns the highest number found, or null if no patients exist yet.
     * Query extracts the numeric suffix from UHIDs starting with 'P'.
     */
    @Query(
        """
        SELECT MAX(
            CAST(
                SUBSTR(uhid, 2) AS INTEGER
            )
        ) 
        FROM patients 
        WHERE uhid LIKE 'P%' 
        AND LENGTH(uhid) = 7
    """
    )
    suspend fun getMaxUhidNumber(): Int?
}