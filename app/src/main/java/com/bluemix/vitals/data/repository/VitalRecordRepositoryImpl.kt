package com.bluemix.vitals.data.repository

import com.bluemix.vitals.data.local.dao.PatientDao
import com.bluemix.vitals.data.local.dao.VitalRecordDao
import com.bluemix.vitals.data.local.entity.toDomain
import com.bluemix.vitals.data.local.entity.toEntity
import com.bluemix.vitals.domain.model.DashboardSummary
import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.domain.model.VitalRecordComparator
import com.bluemix.vitals.domain.repository.VitalRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

/**
 * Implementation of VitalRecordRepository
 *
 * Handles vital record data operations using Room database
 */
class VitalRecordRepositoryImpl(
    private val vitalRecordDao: VitalRecordDao,
    private val patientDao: PatientDao
) : VitalRecordRepository {

    override fun getVitalRecordsByPatient(patientId: Long): Flow<List<VitalRecord>> {
        return vitalRecordDao.getVitalRecordsByPatient(patientId)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getVitalRecordById(recordId: Long): Flow<VitalRecord?> {
        return vitalRecordDao.getVitalRecordById(recordId)
            .map { it?.toDomain() }
    }

    override fun getLatestVitalRecord(patientId: Long): Flow<VitalRecord?> {
        return vitalRecordDao.getLatestVitalRecord(patientId)
            .map { it?.toDomain() }
    }

    override fun getTodayVitalRecords(patientId: Long): Flow<List<VitalRecord>> {
        return vitalRecordDao.getTodayVitalRecords(patientId)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getVitalRecordsByDate(patientId: Long, date: LocalDate): Flow<List<VitalRecord>> {
        val dateString = date.toString() // ISO format YYYY-MM-DD
        return vitalRecordDao.getVitalRecordsByDate(patientId, dateString)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getVitalRecordsByDateRange(
        patientId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<VitalRecord>> {
        val startString = "${startDate}T00:00:00" // Start of day
        val endString = "${endDate}T23:59:59"     // End of day
        return vitalRecordDao.getVitalRecordsByDateRange(patientId, startString, endString)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getDashboardSummary(patientId: Long): Flow<DashboardSummary?> {
        // Combine patient, latest record, and today's records
        return combine(
            patientDao.getPatientById(patientId),
            vitalRecordDao.getLatestVitalRecord(patientId),
            vitalRecordDao.getTodayVitalRecords(patientId)
        ) { patientEntity, latestEntity, todayEntities ->

            val patient = patientEntity?.toDomain() ?: return@combine null
            val latest = latestEntity?.toDomain()
            val todayRecords = todayEntities.map { it.toDomain() }

            // Find best and worst of the day
            var best: VitalRecord? = null
            var worst: VitalRecord? = null

            todayRecords.forEach { record ->
                best = VitalRecordComparator.getBetter(best, record)
                worst = VitalRecordComparator.getWorse(worst, record)
            }

            DashboardSummary(
                patient = patient,
                latestReading = latest,
                bestReadingOfDay = best,
                worstReadingOfDay = worst
            )
        }
    }

    override suspend fun addVitalRecord(record: VitalRecord): Result<Long> {
        return try {
            val id = vitalRecordDao.insertVitalRecord(record.toEntity())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addVitalRecords(records: List<VitalRecord>): Result<List<Long>> {
        return try {
            val entities = records.map { it.toEntity() }
            val ids = vitalRecordDao.insertVitalRecords(entities)
            Result.success(ids)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateVitalRecord(record: VitalRecord): Result<Unit> {
        return try {
            vitalRecordDao.updateVitalRecord(record.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteVitalRecord(recordId: Long): Result<Unit> {
        return try {
            vitalRecordDao.deleteVitalRecordById(recordId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAllVitalRecordsForPatient(patientId: Long): Result<Unit> {
        return try {
            vitalRecordDao.deleteAllVitalRecordsForPatient(patientId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVitalRecordCount(patientId: Long): Int {
        return vitalRecordDao.getVitalRecordCount(patientId)
    }

    override suspend fun getTodayVitalRecordCount(patientId: Long): Int {
        return vitalRecordDao.getTodayVitalRecordCount(patientId)
    }
}