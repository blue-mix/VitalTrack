package com.bluemix.vitals.domain.model

/**
 * Contains all vital sign thresholds for a specific age group and gender
 *
 * Includes both:
 * 1. Hard validation limits (universal - prevent impossible values)
 * 2. Clinical thresholds (age/gender specific - flag medical concerns)
 */
data class VitalThresholds(
    val ageGroup: AgeGroup,
    val gender: Gender,
    val temperature: VitalRange,
    val pulse: VitalRangeInt,
    val respiratoryRate: VitalRangeInt,
    val spo2: VitalRangeInt,
    val systolic: VitalRangeInt,
    val diastolic: VitalRangeInt
)

/**
 * Provides threshold rules based on age and gender
 *
 * Rules are based on medical guidelines:
 * - Hard limits: Universal "stop-typo" rules
 * - Clinical thresholds: Age/gender specific normal ranges
 */
object VitalThresholdsProvider {

    private val thresholds = mapOf(
        // ========== CHILD MALE (<12 years) ==========
        Pair(AgeGroup.CHILD, Gender.MALE) to VitalThresholds(
            ageGroup = AgeGroup.CHILD,
            gender = Gender.MALE,

            // Temperature (°F)
            // Hard: 90-110°F | Normal: 97.8-99.5°F | Critical: <95°F or >100.4°F
            temperature = VitalRange(
                hardMin = 90.0,
                hardMax = 110.0,
                criticalLow = 95.0,
                warningLow = 97.0,
                normalMin = 97.8,
                normalMax = 99.5,
                warningHigh = 100.4,
                criticalHigh = 102.0
            ),

            // Pulse (bpm)
            // Hard: 30-250 bpm | Normal: 75-120 bpm | Critical: <60 or >140
            pulse = VitalRangeInt(
                hardMin = 30,
                hardMax = 250,
                criticalLow = 60,
                warningLow = 70,
                normalMin = 75,
                normalMax = 120,
                warningHigh = 130,
                criticalHigh = 140
            ),

            // Respiratory Rate (breaths/min)
            // Hard: 5-100 | Normal: 18-30 | Critical: <15 or >40
            respiratoryRate = VitalRangeInt(
                hardMin = 5,
                hardMax = 100,
                criticalLow = 15,
                warningLow = 16,
                normalMin = 18,
                normalMax = 30,
                warningHigh = 35,
                criticalHigh = 40
            ),

            // SpO2 (%)
            // Hard: 50-100% | Normal: 95-100% | Critical: <92%
            spo2 = VitalRangeInt(
                hardMin = 50,
                hardMax = 100,
                criticalLow = 92,
                warningLow = 93,
                normalMin = 95,
                normalMax = 100,
                warningHigh = 100,
                criticalHigh = 100
            ),

            // Systolic BP (mmHg)
            // Hard: 40-250 | Normal: 90-115 | Critical: <80 or >120
            systolic = VitalRangeInt(
                hardMin = 40,
                hardMax = 250,
                criticalLow = 80,
                warningLow = 85,
                normalMin = 90,
                normalMax = 115,
                warningHigh = 118,
                criticalHigh = 120
            ),

            // Diastolic BP (mmHg)
            // Hard: 20-150 | Normal: 55-75 | Critical: <50 or >80
            diastolic = VitalRangeInt(
                hardMin = 20,
                hardMax = 150,
                criticalLow = 50,
                warningLow = 52,
                normalMin = 55,
                normalMax = 75,
                warningHigh = 78,
                criticalHigh = 80
            )
        ),

        // ========== CHILD FEMALE (<12 years) ==========
        Pair(AgeGroup.CHILD, Gender.FEMALE) to VitalThresholds(
            ageGroup = AgeGroup.CHILD,
            gender = Gender.FEMALE,

            // Temperature (°F) - Same as male
            temperature = VitalRange(
                hardMin = 90.0,
                hardMax = 110.0,
                criticalLow = 95.0,
                warningLow = 97.0,
                normalMin = 97.8,
                normalMax = 99.5,
                warningHigh = 100.4,
                criticalHigh = 102.0
            ),

            // Pulse (bpm) - Same as male for children
            pulse = VitalRangeInt(
                hardMin = 30,
                hardMax = 250,
                criticalLow = 60,
                warningLow = 70,
                normalMin = 75,
                normalMax = 120,
                warningHigh = 130,
                criticalHigh = 140
            ),

            // Respiratory Rate - Same as male
            respiratoryRate = VitalRangeInt(
                hardMin = 5,
                hardMax = 100,
                criticalLow = 15,
                warningLow = 16,
                normalMin = 18,
                normalMax = 30,
                warningHigh = 35,
                criticalHigh = 40
            ),

            // SpO2 - Same as male
            spo2 = VitalRangeInt(
                hardMin = 50,
                hardMax = 100,
                criticalLow = 92,
                warningLow = 93,
                normalMin = 95,
                normalMax = 100,
                warningHigh = 100,
                criticalHigh = 100
            ),

            // Systolic BP - Same as male for children
            systolic = VitalRangeInt(
                hardMin = 40,
                hardMax = 250,
                criticalLow = 80,
                warningLow = 85,
                normalMin = 90,
                normalMax = 115,
                warningHigh = 118,
                criticalHigh = 120
            ),

            // Diastolic BP - Same as male for children
            diastolic = VitalRangeInt(
                hardMin = 20,
                hardMax = 150,
                criticalLow = 50,
                warningLow = 52,
                normalMin = 55,
                normalMax = 75,
                warningHigh = 78,
                criticalHigh = 80
            )
        ),

        // ========== ADULT MALE (≥12 years) ==========
        Pair(AgeGroup.ADULT, Gender.MALE) to VitalThresholds(
            ageGroup = AgeGroup.ADULT,
            gender = Gender.MALE,

            // Temperature (°F)
            // Hard: 90-110°F | Normal: 97.7-99.5°F | Critical: <95°F or >100.4°F
            temperature = VitalRange(
                hardMin = 90.0,
                hardMax = 110.0,
                criticalLow = 95.0,
                warningLow = 96.5,
                normalMin = 97.7,
                normalMax = 99.5,
                warningHigh = 100.4,
                criticalHigh = 102.0
            ),

            // Pulse (bpm)
            // Hard: 30-250 bpm | Normal: 60-100 bpm | Critical: <50 or >120
            pulse = VitalRangeInt(
                hardMin = 30,
                hardMax = 250,
                criticalLow = 50,
                warningLow = 55,
                normalMin = 60,
                normalMax = 100,
                warningHigh = 110,
                criticalHigh = 120
            ),

            // Respiratory Rate (breaths/min)
            // Hard: 5-100 | Normal: 12-20 | Critical: <10 or >25
            respiratoryRate = VitalRangeInt(
                hardMin = 5,
                hardMax = 100,
                criticalLow = 10,
                warningLow = 11,
                normalMin = 12,
                normalMax = 20,
                warningHigh = 23,
                criticalHigh = 25
            ),

            // SpO2 (%)
            // Hard: 50-100% | Normal: 95-100% | Critical: <90%
            spo2 = VitalRangeInt(
                hardMin = 50,
                hardMax = 100,
                criticalLow = 90,
                warningLow = 91,
                normalMin = 95,
                normalMax = 100,
                warningHigh = 100,
                criticalHigh = 100
            ),

            // Systolic BP (mmHg)
            // Hard: 40-250 | Normal: 110-130 | Critical: <90 or >140
            systolic = VitalRangeInt(
                hardMin = 40,
                hardMax = 250,
                criticalLow = 90,
                warningLow = 100,
                normalMin = 110,
                normalMax = 130,
                warningHigh = 135,
                criticalHigh = 140
            ),

            // Diastolic BP (mmHg)
            // Hard: 20-150 | Normal: 70-85 | Critical: <60 or >90
            diastolic = VitalRangeInt(
                hardMin = 20,
                hardMax = 150,
                criticalLow = 60,
                warningLow = 65,
                normalMin = 70,
                normalMax = 85,
                warningHigh = 88,
                criticalHigh = 90
            )
        ),

        // ========== ADULT FEMALE (≥12 years) ==========
        Pair(AgeGroup.ADULT, Gender.FEMALE) to VitalThresholds(
            ageGroup = AgeGroup.ADULT,
            gender = Gender.FEMALE,

            // Temperature (°F) - Same as male
            temperature = VitalRange(
                hardMin = 90.0,
                hardMax = 110.0,
                criticalLow = 95.0,
                warningLow = 96.5,
                normalMin = 97.7,
                normalMax = 99.5,
                warningHigh = 100.4,
                criticalHigh = 102.0
            ),

            // Pulse (bpm) - Same as male
            pulse = VitalRangeInt(
                hardMin = 30,
                hardMax = 250,
                criticalLow = 50,
                warningLow = 55,
                normalMin = 60,
                normalMax = 100,
                warningHigh = 110,
                criticalHigh = 120
            ),

            // Respiratory Rate - Same as male
            respiratoryRate = VitalRangeInt(
                hardMin = 5,
                hardMax = 100,
                criticalLow = 10,
                warningLow = 11,
                normalMin = 12,
                normalMax = 20,
                warningHigh = 23,
                criticalHigh = 25
            ),

            // SpO2 - Same as male
            spo2 = VitalRangeInt(
                hardMin = 50,
                hardMax = 100,
                criticalLow = 90,
                warningLow = 91,
                normalMin = 95,
                normalMax = 100,
                warningHigh = 100,
                criticalHigh = 100
            ),

            // Systolic BP (mmHg) - Slightly lower for females
            // Hard: 40-250 | Normal: 105-125 | Critical: <90 or >140
            systolic = VitalRangeInt(
                hardMin = 40,
                hardMax = 250,
                criticalLow = 90,
                warningLow = 95,
                normalMin = 105,
                normalMax = 125,
                warningHigh = 130,
                criticalHigh = 140
            ),

            // Diastolic BP (mmHg) - Slightly lower for females
            // Hard: 20-150 | Normal: 65-80 | Critical: <60 or >90
            diastolic = VitalRangeInt(
                hardMin = 20,
                hardMax = 150,
                criticalLow = 60,
                warningLow = 62,
                normalMin = 65,
                normalMax = 80,
                warningHigh = 85,
                criticalHigh = 90
            )
        )
    )

    /**
     * Get thresholds for a specific age group and gender
     * @throws IllegalArgumentException if no thresholds found
     */
    fun getThresholds(ageGroup: AgeGroup, gender: Gender): VitalThresholds {
        return thresholds[Pair(ageGroup, gender)]
            ?: throw IllegalArgumentException("No thresholds found for $ageGroup, $gender")
    }

    /**
     * Get thresholds based on age and gender
     * @param age Patient's age in years
     * @param gender Patient's gender
     */
    fun getThresholds(age: Int, gender: Gender): VitalThresholds {
        val ageGroup = AgeGroup.fromAge(age)
        return getThresholds(ageGroup, gender)
    }

    /**
     * Get thresholds for a patient
     */
    fun getThresholds(patient: Patient): VitalThresholds {
        return getThresholds(patient.age, patient.gender)
    }
}