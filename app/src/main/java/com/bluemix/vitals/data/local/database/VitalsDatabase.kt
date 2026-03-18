package com.bluemix.vitals.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bluemix.vitals.data.local.dao.PatientDao
import com.bluemix.vitals.data.local.dao.VitalRecordDao
import com.bluemix.vitals.data.local.entity.PatientEntity
import com.bluemix.vitals.data.local.entity.VitalRecordEntity

/**
 * Room Database for Vitals Tracker Application
 *
 * Contains two tables:
 * 1. patients - Stores patient information
 * 2. vital_records - Stores vital sign measurements with foreign key to patients
 *
 * Version: 1
 */
@Database(
    entities = [
        PatientEntity::class,
        VitalRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VitalsDatabase : RoomDatabase() {

    /**
     * Get the DAO for Patient operations
     */
    abstract fun patientDao(): PatientDao

    /**
     * Get the DAO for Vital Record operations
     */
    abstract fun vitalRecordDao(): VitalRecordDao

    companion object {
        /**
         * Database name constant
         */
        const val DATABASE_NAME = "vitals_tracker.db"
    }
}