//package com.bluemix.vitals.data.repository
//
//import com.bluemix.vitals.data.local.dao.PatientDao
//import com.bluemix.vitals.data.local.entity.toDomain
//import com.bluemix.vitals.data.local.entity.toEntity
//import com.bluemix.vitals.domain.model.Patient
//import com.bluemix.vitals.domain.repository.PatientRepository
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.map
//
///**
// * Implementation of PatientRepository
// *
// * Handles patient data operations using Room database
// */
//class PatientRepositoryImpl(
//    private val patientDao: PatientDao
//) : PatientRepository {
//
//    override fun getAllPatients(): Flow<List<Patient>> {
//        return patientDao.getAllPatients()
//            .map { entities -> entities.map { it.toDomain() } }
//    }
//
//    override fun getPatientById(patientId: Long): Flow<Patient?> {
//        return patientDao.getPatientById(patientId)
//            .map { it?.toDomain() }
//    }
//
//    override suspend fun getPatientByUhid(uhid: String): Patient? {
//        return patientDao.getPatientByUhid(uhid)?.toDomain()
//    }
//
//    override suspend fun getPatientByUuid(uuid: String): Patient? {
//        return patientDao.getPatientByUuid(uuid)?.toDomain()
//    }
//
//    override fun searchPatients(query: String): Flow<List<Patient>> {
//        return patientDao.searchPatients(query)
//            .map { entities -> entities.map { it.toDomain() } }
//    }
//
//    override suspend fun addPatient(patient: Patient): Result<Long> {
//        return try {
//            // Validate unique constraints
//            if (patientDao.uhidExists(patient.uhid)) {
//                return Result.failure(
//                    IllegalArgumentException("UHID '${patient.uhid}' already exists")
//                )
//            }
//
//            if (patientDao.uuidExists(patient.uuid)) {
//                return Result.failure(
//                    IllegalArgumentException("UUID '${patient.uuid}' already exists")
//                )
//            }
//
//            // Insert patient
//            val id = patientDao.insertPatient(patient.toEntity())
//            Result.success(id)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    override suspend fun updatePatient(patient: Patient): Result<Unit> {
//        return try {
//            // Check if another patient has the same UHID
//            val existingByUhid = patientDao.getPatientByUhid(patient.uhid)
//            if (existingByUhid != null && existingByUhid.id != patient.id) {
//                return Result.failure(
//                    IllegalArgumentException("UHID '${patient.uhid}' already exists")
//                )
//            }
//
//            // Check if another patient has the same UUID
//            val existingByUuid = patientDao.getPatientByUuid(patient.uuid)
//            if (existingByUuid != null && existingByUuid.id != patient.id) {
//                return Result.failure(
//                    IllegalArgumentException("UUID '${patient.uuid}' already exists")
//                )
//            }
//
//            patientDao.updatePatient(patient.toEntity())
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    override suspend fun deletePatient(patientId: Long): Result<Unit> {
//        return try {
//            patientDao.deletePatientById(patientId)
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    override suspend fun getPatientCount(): Int {
//        return patientDao.getPatientCount()
//    }
//
//    override suspend fun uhidExists(uhid: String): Boolean {
//        return patientDao.uhidExists(uhid)
//    }
//
//    override suspend fun uuidExists(uuid: String): Boolean {
//        return patientDao.uuidExists(uuid)
//    }
//}

package com.bluemix.vitals.data.repository

import com.bluemix.vitals.data.local.dao.PatientDao
import com.bluemix.vitals.data.local.entity.toDomain
import com.bluemix.vitals.data.local.entity.toEntity
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementation of PatientRepository
 *
 * Handles patient data operations using Room database
 */
class PatientRepositoryImpl(
    private val patientDao: PatientDao
) : PatientRepository {

    override fun getAllPatients(): Flow<List<Patient>> {
        return patientDao.getAllPatients()
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getPatientById(patientId: Long): Flow<Patient?> {
        return patientDao.getPatientById(patientId)
            .map { it?.toDomain() }
    }

    override suspend fun getPatientByUhid(uhid: String): Patient? {
        return patientDao.getPatientByUhid(uhid)?.toDomain()
    }

    override suspend fun getPatientByUuid(uuid: String): Patient? {
        return patientDao.getPatientByUuid(uuid)?.toDomain()
    }

    override fun searchPatients(query: String): Flow<List<Patient>> {
        return patientDao.searchPatients(query)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun addPatient(patient: Patient): Result<Long> {
        return try {
            // No need to validate UHID uniqueness since it's auto-generated
            // But UUID still needs checking if custom UUIDs are allowed
            if (patientDao.uuidExists(patient.uuid)) {
                return Result.failure(
                    IllegalArgumentException("UUID '${patient.uuid}' already exists")
                )
            }

            // Insert patient
            val id = patientDao.insertPatient(patient.toEntity())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePatient(patient: Patient): Result<Unit> {
        return try {
            // UHID should not change during update, but check UUID
            val existingByUuid = patientDao.getPatientByUuid(patient.uuid)
            if (existingByUuid != null && existingByUuid.id != patient.id) {
                return Result.failure(
                    IllegalArgumentException("UUID '${patient.uuid}' already exists")
                )
            }

            patientDao.updatePatient(patient.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletePatient(patientId: Long): Result<Unit> {
        return try {
            patientDao.deletePatientById(patientId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPatientCount(): Int {
        return patientDao.getPatientCount()
    }

    override suspend fun uhidExists(uhid: String): Boolean {
        return patientDao.uhidExists(uhid)
    }

    override suspend fun uuidExists(uuid: String): Boolean {
        return patientDao.uuidExists(uuid)
    }

    override suspend fun generateNextUhid(): String {
        val maxNumber = patientDao.getMaxUhidNumber() ?: 0
        val nextNumber = maxNumber + 1
        return String.format("P%06d", nextNumber)
    }
}