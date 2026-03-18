//package com.bluemix.vitals.core.seeder
//
//import com.bluemix.vitals.domain.model.Gender
//import com.bluemix.vitals.domain.model.Patient
//import com.bluemix.vitals.domain.repository.PatientRepository
//import com.bluemix.vitals.domain.usecase.patient.AddPatientUseCase
//import com.bluemix.vitals.domain.usecase.vitals.AddVitalRecordUseCase
//import com.bluemix.vitals.domain.usecase.vitals.AddVitalResult
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext
//
///**
// * Seeds the database with realistic demo patients and vital records.
// *
// * Covers all 4 threshold profiles:
// *   - Adult Male   (≥18, Male)
// *   - Adult Female (≥18, Female)
// *   - Child Male   (<12, Male)
// *   - Child Female (<12, Female)
// *
// * Each patient gets records in three categories:
// *   - Normal     — healthy baseline readings
// *   - Warning    — borderline / mildly elevated readings
// *   - Critical   — dangerously abnormal readings
// *
// * Safe to call on every app launch — skips seeding if patients already exist.
// */
//class DataSeeder(
//    private val patientRepository: PatientRepository,
//    private val addPatientUseCase: AddPatientUseCase,
//    private val addVitalRecordUseCase: AddVitalRecordUseCase
//) {
//
//    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
//        val existingCount = patientRepository.getPatientCount()
//        if (existingCount > 0) return@withContext // Already seeded
//
//        seedPatients()
//    }
//
//    // ─────────────────────────────────────────────────────────────
//    //  Patient definitions
//    // ─────────────────────────────────────────────────────────────
//
//    private data class SeedPatient(
//        val uhid: String,
//        val name: String,
//        val gender: Gender,
//        val age: Int,
//        val mobile: String?,
//        val records: List<VitalSeed>
//    )
//
//    private data class VitalSeed(
//        val temperature: Double,
//        val pulse: Int,
//        val respiratoryRate: Int,
//        val spo2: Int,
//        val systolic: Int,
//        val diastolic: Int,
//        val note: String = ""      // for readability only, not stored
//    )
//
//    private val patients = listOf(
//
//        // ── 1. Adult Male — Rajesh Kumar (35) ──────────────────────
//        SeedPatient(
//            uhid = "ADM001", name = "Rajesh Kumar", gender = Gender.MALE, age = 35,
//            mobile = "9876543210",
//            records = listOf(
//                // Normal readings
//                VitalSeed(98.6, 72, 16, 98, 120, 80, "normal"),
//                VitalSeed(98.4, 68, 15, 99, 118, 78, "normal"),
//                VitalSeed(98.8, 75, 17, 97, 122, 82, "normal"),
//                VitalSeed(99.0, 70, 16, 98, 119, 79, "normal"),
//                // Warning readings
//                VitalSeed(100.2, 98, 22, 94, 138, 91, "warning - elevated BP + RR"),
//                VitalSeed(99.8, 52, 20, 94, 135, 89, "warning - low pulse + low SpO2"),
//                VitalSeed(100.0, 95, 21, 95, 137, 90, "warning - elevated"),
//                // Critical readings
//                VitalSeed(103.5, 130, 30, 88, 170, 108, "critical - fever + hypertension"),
//                VitalSeed(95.5, 42, 28, 85, 165, 105, "critical - hypothermia + bradycardia"),
//                VitalSeed(104.0, 135, 32, 86, 175, 112, "critical - all critical")
//            )
//        ),
//
//        // ── 2. Adult Female — Priya Sharma (28) ────────────────────
//        SeedPatient(
//            uhid = "ADF001", name = "Priya Sharma", gender = Gender.FEMALE, age = 28,
//            mobile = "9812345678",
//            records = listOf(
//                // Normal
//                VitalSeed(98.2, 76, 16, 98, 115, 75, "normal"),
//                VitalSeed(98.4, 78, 15, 99, 112, 72, "normal"),
//                VitalSeed(98.6, 74, 17, 98, 118, 76, "normal"),
//                VitalSeed(98.0, 80, 16, 97, 116, 74, "normal"),
//                VitalSeed(98.3, 77, 16, 99, 114, 73, "normal"),
//                // Warning
//                VitalSeed(100.1, 103, 23, 93, 135, 88, "warning - tachycardia"),
//                VitalSeed(99.7, 50, 21, 93, 134, 87, "warning - bradycardia"),
//                VitalSeed(100.3, 100, 22, 94, 133, 86, "warning - borderline"),
//                // Critical
//                VitalSeed(104.2, 138, 34, 84, 168, 108, "critical - sepsis-like"),
//                VitalSeed(96.0, 40, 8,  89, 85,  52, "critical - shock")
//            )
//        ),
//
//        // ── 3. Child Male — Arjun Patel (8) ────────────────────────
//        SeedPatient(
//            uhid = "CHM001", name = "Arjun Patel", gender = Gender.MALE, age = 8,
//            mobile = null,
//            records = listOf(
//                // Normal (child ranges: pulse 75-120, RR 18-30, BP 90-110/55-70)
//                VitalSeed(98.6, 90,  22, 98, 100, 62, "normal child"),
//                VitalSeed(98.4, 95,  24, 99, 102, 64, "normal child"),
//                VitalSeed(98.8, 88,  20, 98, 98,  60, "normal child"),
//                VitalSeed(99.0, 100, 23, 97, 104, 65, "normal child"),
//                // Warning (child: warning pulse <70 or >130, RR <15 or >35)
//                VitalSeed(100.2, 135, 36, 93, 118, 78, "warning child - tachycardia"),
//                VitalSeed(100.0, 68,  14, 93, 116, 76, "warning child - bradycardia + low RR"),
//                // Critical (child: critical pulse <60 or >140, SpO2 <90)
//                VitalSeed(104.0, 145, 40, 87, 132, 86, "critical child - fever + tachycardia"),
//                VitalSeed(95.8, 55,  9,  86, 80,  48, "critical child - hypothermia + bradycardia"),
//                VitalSeed(103.8, 148, 42, 85, 135, 88, "critical child - all critical")
//            )
//        ),
//
//        // ── 4. Child Female — Meera Singh (10) ─────────────────────
//        SeedPatient(
//            uhid = "CHF001", name = "Meera Singh", gender = Gender.FEMALE, age = 10,
//            mobile = "9900112233",
//            records = listOf(
//                // Normal
//                VitalSeed(98.4, 88,  22, 99, 98,  60, "normal child female"),
//                VitalSeed(98.6, 92,  20, 98, 100, 62, "normal child female"),
//                VitalSeed(98.2, 85,  21, 98, 96,  58, "normal child female"),
//                // Warning
//                VitalSeed(100.3, 132, 37, 93, 120, 80, "warning - tachycardia"),
//                VitalSeed(99.9, 67,  13, 94, 118, 78, "warning - borderline low"),
//                // Critical
//                VitalSeed(103.6, 142, 41, 87, 130, 84, "critical child female"),
//                VitalSeed(96.2, 54,  8,  88, 78,  46, "critical child female - shock"),
//            )
//        ),
//
//        // ── 5. Elderly Male — Suresh Mehta (68) ────────────────────
//        SeedPatient(
//            uhid = "ELM001", name = "Suresh Mehta", gender = Gender.MALE, age = 68,
//            mobile = "9765432100",
//            records = listOf(
//                // Normal (adult thresholds apply, just older patient)
//                VitalSeed(98.2, 65, 16, 96, 128, 82, "normal elderly"),
//                VitalSeed(98.0, 62, 15, 97, 125, 80, "normal elderly"),
//                VitalSeed(98.4, 68, 17, 96, 130, 84, "normal elderly"),
//                // Warning (SpO2 drops common in elderly)
//                VitalSeed(99.8, 100, 24, 92, 142, 93, "warning - SpO2 + BP"),
//                VitalSeed(100.1, 48,  22, 92, 140, 91, "warning - bradycardia"),
//                VitalSeed(99.6, 98,  23, 93, 140, 92, "warning - borderline all"),
//                // Critical
//                VitalSeed(104.5, 136, 33, 84, 178, 112, "critical elderly - hypertensive crisis"),
//                VitalSeed(95.2, 38,  7,  82, 85,  50,  "critical elderly - septic shock")
//            )
//        ),
//
//        // ── 6. Adult Female — Anita Reddy (45) — mostly critical ───
//        SeedPatient(
//            uhid = "ADF002", name = "Anita Reddy", gender = Gender.FEMALE, age = 45,
//            mobile = "9988776655",
//            records = listOf(
//                // Normal — a few good baselines
//                VitalSeed(98.6, 74, 16, 98, 116, 74, "normal"),
//                VitalSeed(98.4, 76, 15, 99, 118, 76, "normal"),
//                // Warning
//                VitalSeed(100.0, 105, 24, 93, 138, 90, "warning"),
//                VitalSeed(99.8, 48,  22, 93, 136, 88, "warning - bradycardia"),
//                // Critical — this patient needs attention
//                VitalSeed(104.8, 140, 36, 83, 175, 114, "critical - hypertensive crisis"),
//                VitalSeed(95.0, 36,  6,  81, 80,  48,  "critical - severe shock"),
//                VitalSeed(103.9, 142, 38, 85, 172, 110, "critical"),
//                VitalSeed(104.2, 138, 35, 84, 170, 108, "critical")
//            )
//        )
//    )
//
//    // ─────────────────────────────────────────────────────────────
//    //  Seeding logic
//    // ─────────────────────────────────────────────────────────────
//
//    private suspend fun seedPatients() {
//        patients.forEach { seedPatient ->
//            // Add patient
//            val result = addPatientUseCase(
//                uhid = seedPatient.uhid,
//                name = seedPatient.name,
//                gender = seedPatient.gender,
//                age = seedPatient.age,
//                mobile = seedPatient.mobile
//            )
//
//            val patientId = result.getOrNull() ?: return@forEach
//
//            // Fetch the saved patient domain object (needed for threshold evaluation)
//            val patient = patientRepository.getPatientByUhid(seedPatient.uhid) ?: return@forEach
//
//            // Add vital records
//            seedPatient.records.forEach { vital ->
//                addVitalRecordUseCase(
//                    patient = patient,
//                    temperature = vital.temperature,
//                    pulse = vital.pulse,
//                    respiratoryRate = vital.respiratoryRate,
//                    spo2 = vital.spo2,
//                    systolic = vital.systolic,
//                    diastolic = vital.diastolic
//                )
//            }
//        }
//    }
//}
package com.bluemix.vitals.core.mock

import com.bluemix.vitals.domain.model.Gender
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.repository.PatientRepository
import com.bluemix.vitals.domain.usecase.patient.AddPatientUseCase
import com.bluemix.vitals.domain.usecase.vitals.AddVitalRecordUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Seeds the database with comprehensive demo data covering all edge cases.
 *
 * 12 Patients across all profiles:
 *   - Adult Male/Female (18-65)
 *   - Child Male/Female (<12)
 *   - Elderly Male/Female (>65)
 *   - Edge cases: newborn, teenager, very elderly
 *
 * 60+ vital records demonstrating:
 *   - Normal baseline values
 *   - Warning-level deviations
 *   - Critical emergency scenarios
 *   - Progressive deterioration patterns
 *   - Recovery trends
 *
 * Safe to call on every app launch — skips seeding if patients already exist.
 */
class DataSeeder(
    private val patientRepository: PatientRepository,
    private val addPatientUseCase: AddPatientUseCase,
    private val addVitalRecordUseCase: AddVitalRecordUseCase
) {

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        val existingCount = patientRepository.getPatientCount()
        if (existingCount > 0) return@withContext // Already seeded

        seedPatients()
    }

    // ─────────────────────────────────────────────────────────────
    //  Patient definitions
    // ─────────────────────────────────────────────────────────────

    private data class SeedPatient(
        val name: String,
        val gender: Gender,
        val age: Int,
        val mobile: String?,
        val records: List<VitalSeed>
    )

    private data class VitalSeed(
        val temperature: Double,
        val pulse: Int,
        val respiratoryRate: Int,
        val spo2: Int,
        val systolic: Int,
        val diastolic: Int,
        val note: String = ""      // for readability only, not stored
    )

    private val patients = listOf(

        // ══════════════════════════════════════════════════════════
        //  1. ADULT MALE — HEALTHY BASELINE
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Rajesh Kumar", gender = Gender.MALE, age = 35,
            mobile = "9876543210",
            records = listOf(
                // Perfect health baseline
                VitalSeed(98.6, 72, 16, 98, 120, 80, "ideal baseline"),
                VitalSeed(98.4, 68, 15, 99, 118, 78, "morning resting"),
                VitalSeed(98.8, 75, 17, 97, 122, 82, "post-meal"),
                VitalSeed(99.0, 70, 16, 98, 119, 79, "evening"),
                VitalSeed(98.2, 74, 16, 99, 121, 81, "stable"),
                // Mild warning — exercise recovery
                VitalSeed(99.8, 98, 22, 94, 138, 91, "post-exercise"),
                VitalSeed(100.0, 95, 21, 95, 135, 89, "recovering"),
                // Critical emergency — septic shock
                VitalSeed(103.5, 130, 30, 88, 170, 108, "septic shock"),
                VitalSeed(104.2, 135, 32, 86, 175, 112, "worsening"),
                // Recovery trend
                VitalSeed(100.8, 95, 24, 92, 145, 95, "improving"),
                VitalSeed(99.2, 82, 18, 96, 128, 84, "recovering")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  2. ADULT FEMALE — PRE-DIABETIC + HYPERTENSION
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Priya Sharma", gender = Gender.FEMALE, age = 42,
            mobile = "9812345678",
            records = listOf(
                // Baseline with borderline BP
                VitalSeed(98.4, 76, 16, 98, 130, 85, "baseline borderline BP"),
                VitalSeed(98.6, 78, 15, 99, 132, 86, "slightly elevated"),
                VitalSeed(98.2, 74, 17, 98, 128, 84, "stable"),
                // Warning — hypertensive
                VitalSeed(100.1, 103, 23, 93, 145, 93, "hypertensive warning"),
                VitalSeed(99.8, 100, 22, 94, 142, 91, "persistent HTN"),
                // Critical — hypertensive crisis
                VitalSeed(104.2, 138, 34, 84, 185, 118, "hypertensive crisis"),
                VitalSeed(103.8, 140, 35, 83, 188, 120, "critical HTN"),
                // Treatment response
                VitalSeed(99.0, 88, 20, 95, 138, 88, "post-treatment"),
                VitalSeed(98.6, 80, 18, 97, 128, 82, "stabilizing")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  3. CHILD MALE — ASTHMA PATIENT
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Arjun Patel", gender = Gender.MALE, age = 8,
            mobile = null,
            records = listOf(
                // Normal child baseline (pulse 75-120, RR 18-30)
                VitalSeed(98.6, 90, 22, 98, 100, 62, "normal active child"),
                VitalSeed(98.4, 95, 24, 99, 102, 64, "playing"),
                VitalSeed(98.8, 88, 20, 98, 98, 60, "resting"),
                // Asthma attack — warning
                VitalSeed(99.6, 115, 32, 93, 110, 68, "mild asthma exacerbation"),
                VitalSeed(100.0, 120, 35, 91, 112, 70, "worsening SOB"),
                // Asthma attack — critical
                VitalSeed(99.8, 142, 40, 87, 115, 72, "severe asthma attack"),
                VitalSeed(100.2, 145, 42, 85, 118, 74, "critical respiratory distress"),
                // Post-nebulizer recovery
                VitalSeed(99.0, 105, 28, 94, 105, 65, "post-treatment"),
                VitalSeed(98.6, 92, 24, 97, 100, 62, "recovered")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  4. CHILD FEMALE — FEVER + DEHYDRATION
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Meera Singh", gender = Gender.FEMALE, age = 10,
            mobile = "9900112233",
            records = listOf(
                // Healthy baseline
                VitalSeed(98.4, 88, 22, 99, 98, 60, "healthy"),
                VitalSeed(98.6, 92, 20, 98, 100, 62, "normal activity"),
                // Viral fever onset
                VitalSeed(101.5, 110, 28, 96, 105, 65, "fever starting"),
                VitalSeed(102.8, 125, 32, 94, 108, 68, "high fever"),
                // Dehydration sets in
                VitalSeed(103.2, 135, 36, 91, 95, 58, "dehydrated tachycardia"),
                VitalSeed(103.6, 142, 38, 88, 92, 55, "severe dehydration"),
                // Rehydration + fever reduction
                VitalSeed(101.0, 115, 30, 94, 100, 62, "rehydrating"),
                VitalSeed(99.2, 95, 24, 97, 98, 60, "recovering"),
                VitalSeed(98.5, 88, 22, 98, 98, 60, "resolved")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  5. ELDERLY MALE — COPD + HEART FAILURE
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Suresh Mehta", gender = Gender.MALE, age = 72,
            mobile = "9765432100",
            records = listOf(
                // Baseline with chronic hypoxia
                VitalSeed(98.0, 65, 18, 92, 135, 85, "COPD baseline"),
                VitalSeed(98.2, 62, 17, 93, 138, 86, "at rest"),
                VitalSeed(98.4, 68, 19, 91, 140, 88, "chronic stable"),
                // COPD exacerbation — warning
                VitalSeed(99.5, 95, 26, 88, 148, 92, "exacerbation starting"),
                VitalSeed(100.0, 100, 28, 86, 152, 95, "worsening dyspnea"),
                // Acute on chronic heart failure — critical
                VitalSeed(99.8, 115, 32, 82, 165, 100, "acute decompensation"),
                VitalSeed(100.5, 120, 35, 80, 170, 105, "cardiogenic shock"),
                VitalSeed(101.0, 125, 38, 78, 175, 108, "critical CHF"),
                // ICU stabilization
                VitalSeed(99.0, 85, 24, 88, 145, 90, "diuresed"),
                VitalSeed(98.5, 72, 20, 91, 138, 86, "compensated")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  6. ELDERLY FEMALE — STROKE VICTIM (needs urgent care)
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Anita Reddy", gender = Gender.FEMALE, age = 68,
            mobile = "9988776655",
            records = listOf(
                // Pre-stroke baseline
                VitalSeed(98.6, 74, 16, 97, 145, 92, "hypertensive baseline"),
                VitalSeed(98.4, 76, 15, 98, 148, 94, "uncontrolled HTN"),
                // Acute stroke presentation — critical
                VitalSeed(99.2, 105, 24, 94, 195, 115, "acute stroke onset"),
                VitalSeed(99.8, 110, 26, 92, 200, 120, "hemorrhagic stroke"),
                VitalSeed(100.5, 115, 28, 90, 205, 125, "ICP rising"),
                VitalSeed(101.2, 120, 30, 88, 210, 128, "brainstem compression"),
                // Post-intervention
                VitalSeed(99.5, 92, 22, 93, 165, 100, "post-surgery"),
                VitalSeed(98.8, 82, 18, 95, 148, 92, "stabilizing"),
                VitalSeed(98.4, 78, 17, 96, 142, 88, "improving")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  7. YOUNG ADULT MALE — ATHLETE (bradycardia normal)
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Vikram Rao", gender = Gender.MALE, age = 24,
            mobile = "9123456789",
            records = listOf(
                // Athletic baseline — low pulse is normal
                VitalSeed(98.2, 52, 14, 99, 110, 70, "athlete resting HR"),
                VitalSeed(98.0, 48, 13, 99, 108, 68, "very fit baseline"),
                VitalSeed(98.4, 55, 15, 98, 112, 72, "morning"),
                // Post-workout
                VitalSeed(99.0, 85, 20, 97, 125, 78, "post-cardio"),
                VitalSeed(98.8, 70, 18, 98, 118, 74, "cooling down"),
                // Overtraining syndrome — warning despite fitness
                VitalSeed(99.5, 45, 12, 96, 105, 65, "overtraining fatigue"),
                VitalSeed(100.0, 42, 11, 95, 102, 62, "warning low pulse")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  8. YOUNG ADULT FEMALE — PREGNANCY (2nd trimester)
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Kavya Desai", gender = Gender.FEMALE, age = 28,
            mobile = "9345678901",
            records = listOf(
                // Normal pregnancy vitals (slightly elevated HR/BP)
                VitalSeed(98.8, 88, 18, 98, 118, 75, "20 weeks gestation"),
                VitalSeed(98.6, 90, 17, 99, 120, 76, "normal pregnancy"),
                VitalSeed(98.9, 85, 18, 98, 116, 74, "stable"),
                // Preeclampsia warning
                VitalSeed(99.2, 95, 20, 97, 148, 95, "BP rising concern"),
                VitalSeed(99.5, 100, 22, 96, 152, 98, "warning preeclampsia"),
                // Eclampsia — critical
                VitalSeed(100.0, 110, 26, 94, 168, 110, "severe preeclampsia"),
                VitalSeed(100.5, 118, 28, 92, 175, 115, "eclamptic seizure risk"),
                // Post-delivery stabilization
                VitalSeed(98.8, 82, 18, 97, 128, 80, "postpartum"),
                VitalSeed(98.4, 76, 16, 98, 118, 75, "recovering")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  9. TEENAGER MALE — ANXIETY DISORDER
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Aditya Joshi", gender = Gender.MALE, age = 16,
            mobile = null,
            records = listOf(
                // Calm baseline (still adult thresholds at 16)
                VitalSeed(98.4, 70, 16, 98, 115, 72, "calm state"),
                VitalSeed(98.6, 72, 15, 99, 118, 74, "relaxed"),
                // Panic attack — warning vitals
                VitalSeed(99.0, 120, 28, 95, 135, 85, "panic attack onset"),
                VitalSeed(99.2, 130, 32, 93, 142, 88, "hyperventilating"),
                VitalSeed(99.5, 135, 35, 91, 145, 90, "severe panic"),
                // Post-anxiety management
                VitalSeed(98.8, 90, 22, 96, 125, 78, "breathing exercises"),
                VitalSeed(98.5, 75, 18, 98, 118, 74, "calmed down")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  10. NEWBORN — 6 months old (edge case: very young)
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Baby Sharma", gender = Gender.FEMALE, age = 0,
            mobile = "9456789012",
            records = listOf(
                // Infant baseline (child thresholds but higher HR/RR)
                VitalSeed(98.8, 130, 35, 97, 85, 55, "sleeping infant"),
                VitalSeed(99.0, 135, 38, 96, 88, 58, "awake calm"),
                VitalSeed(98.6, 128, 33, 98, 82, 52, "feeding"),
                // Fever — common in infants
                VitalSeed(100.5, 155, 45, 94, 90, 60, "viral fever"),
                VitalSeed(101.2, 165, 48, 92, 92, 62, "febrile seizure risk"),
                // RSV bronchiolitis — critical
                VitalSeed(100.8, 170, 55, 88, 85, 55, "severe bronchiolitis"),
                VitalSeed(101.5, 175, 58, 85, 82, 52, "respiratory distress"),
                // Recovery
                VitalSeed(99.5, 145, 42, 92, 86, 56, "improving"),
                VitalSeed(98.9, 132, 36, 96, 84, 54, "stable")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  11. VERY ELDERLY MALE — 95 years old (edge case: extreme age)
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Ramprasad Iyer", gender = Gender.MALE, age = 95,
            mobile = null,
            records = listOf(
                // Frail baseline
                VitalSeed(97.8, 58, 16, 91, 145, 82, "frail elderly baseline"),
                VitalSeed(98.0, 60, 15, 92, 148, 84, "morning"),
                VitalSeed(97.6, 55, 14, 90, 142, 80, "afternoon rest"),
                // UTI with sepsis — critical (common in elderly)
                VitalSeed(95.5, 48, 22, 85, 95, 60, "hypothermic sepsis"),
                VitalSeed(96.0, 45, 20, 83, 88, 55, "worsening shock"),
                VitalSeed(96.5, 42, 18, 82, 85, 52, "critical septic shock"),
                // Minimal recovery (poor reserve)
                VitalSeed(97.0, 52, 16, 87, 120, 70, "antibiotics started"),
                VitalSeed(97.5, 56, 15, 89, 138, 78, "slow improvement")
            )
        ),

        // ══════════════════════════════════════════════════════════
        //  12. MIDDLE-AGED MALE — DIABETIC KETOACIDOSIS (DKA)
        // ══════════════════════════════════════════════════════════
        SeedPatient(
            name = "Sandeep Gupta", gender = Gender.MALE, age = 52,
            mobile = "9567890123",
            records = listOf(
                // Uncontrolled diabetes baseline
                VitalSeed(98.6, 82, 18, 97, 138, 88, "poor glycemic control"),
                VitalSeed(98.8, 85, 17, 98, 142, 90, "hyperglycemic"),
                // DKA onset — warning
                VitalSeed(99.8, 105, 26, 94, 128, 78, "DKA starting dehydration"),
                VitalSeed(100.5, 115, 30, 92, 120, 72, "Kussmaul breathing"),
                // DKA crisis — critical
                VitalSeed(99.2, 130, 35, 89, 102, 62, "severe DKA shock"),
                VitalSeed(98.8, 135, 38, 87, 95, 58, "critical acidosis"),
                VitalSeed(99.0, 138, 40, 85, 90, 55, "near arrest"),
                // Insulin + fluids response
                VitalSeed(98.5, 105, 28, 92, 110, 68, "improving acidosis"),
                VitalSeed(98.3, 88, 22, 95, 125, 78, "recovering"),
                VitalSeed(98.4, 80, 18, 97, 135, 85, "stable on insulin")
            )
        )
    )

    // ─────────────────────────────────────────────────────────────
    //  Seeding logic
    // ─────────────────────────────────────────────────────────────

    private suspend fun seedPatients() {
        patients.forEach { seedPatient ->
            // Add patient — UHID auto-generated by AddPatientUseCase
            val result = addPatientUseCase(
                name = seedPatient.name,
                gender = seedPatient.gender,
                age = seedPatient.age,
                mobile = seedPatient.mobile
            )

            val patientId = result.getOrNull() ?: return@forEach

            // Fetch the saved patient domain object
            // We need to get it by searching all patients and finding the one we just added
            // This is a limitation — ideally we'd have a getPatientById(Long) suspend function
            // For now, we'll fetch all patients and find by ID
            patientRepository.getAllPatients()

            // Since getAllPatients returns a Flow, we need to collect it
            // But for seeding, we can use a different approach:
            // Use the patient ID directly to construct a minimal patient object for evaluation

            // Better approach: Search by name (unique enough for seeding)
            patientRepository.getPatientByUhid("") // This won't work

            // WORKAROUND: Since we can't easily get the patient synchronously,
            // we'll construct a temporary patient object for vital evaluation
            val tempPatient = Patient(
                id = patientId,
                uhid = "",
                uuid = "",
                name = seedPatient.name,
                gender = seedPatient.gender,
                age = seedPatient.age,
                mobile = seedPatient.mobile
            )

            // Add vital records
            seedPatient.records.forEach { vital ->
                addVitalRecordUseCase(
                    patient = tempPatient,
                    temperature = vital.temperature,
                    pulse = vital.pulse,
                    respiratoryRate = vital.respiratoryRate,
                    spo2 = vital.spo2,
                    systolic = vital.systolic,
                    diastolic = vital.diastolic
                )
            }
        }
    }
}