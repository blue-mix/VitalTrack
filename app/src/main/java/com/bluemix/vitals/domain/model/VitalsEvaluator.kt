package com.bluemix.vitals.domain.model

/**
 * Rule Engine for evaluating vital signs
 *
 * Implements two-level validation:
 * 1. Hard Validation - Prevents impossible/typo values (universal)
 * 2. Clinical Evaluation - Flags medical concerns (age/gender specific)
 */
object VitalEvaluator {

    /**
     * Validation result containing both hard validation and clinical evaluation
     */
    data class ValidationResult(
        val isValid: Boolean,
        val validationErrors: List<String>,
        val vitalStatus: VitalStatus?
    )

    /**
     * Evaluate all vitals for a patient
     *
     * @param patient The patient for whom vitals are being recorded
     * @param temperature Temperature in °F
     * @param pulse Pulse in bpm
     * @param respiratoryRate Respiratory rate in breaths/min
     * @param spo2 SpO2 percentage
     * @param systolic Systolic blood pressure in mmHg
     * @param diastolic Diastolic blood pressure in mmHg
     * @return ValidationResult with validation status and evaluated severity levels
     */
    fun evaluateVitals(
        patient: Patient,
        temperature: Double,
        pulse: Int,
        respiratoryRate: Int,
        spo2: Int,
        systolic: Int,
        diastolic: Int
    ): ValidationResult {
        val errors = mutableListOf<String>()

        // Get thresholds for this patient
        val thresholds = VitalThresholdsProvider.getThresholds(patient)

        // ========== STEP 1: HARD VALIDATION ==========
        // Check all vitals against hard limits (prevent impossible values)

        if (!thresholds.temperature.isValid(temperature)) {
            errors.add("Temperature: ${thresholds.temperature.getValidationMessage(temperature)}")
        }

        if (!thresholds.pulse.isValid(pulse)) {
            errors.add("Pulse: ${thresholds.pulse.getValidationMessage(pulse)}")
        }

        if (!thresholds.respiratoryRate.isValid(respiratoryRate)) {
            errors.add(
                "Respiratory Rate: ${
                    thresholds.respiratoryRate.getValidationMessage(
                        respiratoryRate
                    )
                }"
            )
        }

        if (!thresholds.spo2.isValid(spo2)) {
            errors.add("SpO₂: ${thresholds.spo2.getValidationMessage(spo2)}")
        }

        if (!thresholds.systolic.isValid(systolic)) {
            errors.add("Systolic BP: ${thresholds.systolic.getValidationMessage(systolic)}")
        }

        if (!thresholds.diastolic.isValid(diastolic)) {
            errors.add("Diastolic BP: ${thresholds.diastolic.getValidationMessage(diastolic)}")
        }

        // If hard validation fails, return early with errors
        if (errors.isNotEmpty()) {
            return ValidationResult(
                isValid = false,
                validationErrors = errors,
                vitalStatus = null
            )
        }

        // ========== STEP 2: CLINICAL EVALUATION ==========
        // Evaluate each vital against age/gender-specific thresholds

        val vitalStatus = VitalStatus(
            temperatureStatus = thresholds.temperature.evaluate(temperature),
            pulseStatus = thresholds.pulse.evaluate(pulse),
            respiratoryRateStatus = thresholds.respiratoryRate.evaluate(respiratoryRate),
            spo2Status = thresholds.spo2.evaluate(spo2),
            systolicStatus = thresholds.systolic.evaluate(systolic),
            diastolicStatus = thresholds.diastolic.evaluate(diastolic)
        )

        return ValidationResult(
            isValid = true,
            validationErrors = emptyList(),
            vitalStatus = vitalStatus
        )
    }

    /**
     * Get detailed evaluation summary for UI display
     */
    data class EvaluationSummary(
        val vital: String,
        val value: String,
        val status: AlertSeverity,
        val message: String
    )

    /**
     * Get a detailed summary of all vital evaluations
     */
    fun getEvaluationSummary(
        patient: Patient,
        temperature: Double,
        pulse: Int,
        respiratoryRate: Int,
        spo2: Int,
        systolic: Int,
        diastolic: Int
    ): List<EvaluationSummary> {
        val thresholds = VitalThresholdsProvider.getThresholds(patient)

        return listOf(
            EvaluationSummary(
                vital = "Temperature",
                value = "$temperature°F",
                status = thresholds.temperature.evaluate(temperature),
                message = thresholds.temperature.getSeverityMessage(temperature)
            ),
            EvaluationSummary(
                vital = "Pulse",
                value = "$pulse bpm",
                status = thresholds.pulse.evaluate(pulse),
                message = thresholds.pulse.getSeverityMessage(pulse)
            ),
            EvaluationSummary(
                vital = "Respiratory Rate",
                value = "$respiratoryRate/min",
                status = thresholds.respiratoryRate.evaluate(respiratoryRate),
                message = thresholds.respiratoryRate.getSeverityMessage(respiratoryRate)
            ),
            EvaluationSummary(
                vital = "SpO₂",
                value = "$spo2%",
                status = thresholds.spo2.evaluate(spo2),
                message = thresholds.spo2.getSeverityMessage(spo2)
            ),
            EvaluationSummary(
                vital = "Systolic BP",
                value = "$systolic mmHg",
                status = thresholds.systolic.evaluate(systolic),
                message = thresholds.systolic.getSeverityMessage(systolic)
            ),
            EvaluationSummary(
                vital = "Diastolic BP",
                value = "$diastolic mmHg",
                status = thresholds.diastolic.evaluate(diastolic),
                message = thresholds.diastolic.getSeverityMessage(diastolic)
            )
        )
    }

    /**
     * Quick validation for individual vitals (useful for real-time input validation)
     */
    fun validateTemperature(value: Double): String? {
        return if (value in 90.0..110.0) null else "Temperature must be between 90°F and 110°F"
    }

    fun validatePulse(value: Int): String? {
        return if (value in 30..250) null else "Pulse must be between 30 and 250 bpm"
    }

    fun validateRespiratoryRate(value: Int): String? {
        return if (value in 5..100) null else "Respiratory rate must be between 5 and 100 breaths/min"
    }

    fun validateSpo2(value: Int): String? {
        return if (value in 50..100) null else "SpO₂ must be between 50% and 100%"
    }

    fun validateSystolic(value: Int): String? {
        return if (value in 40..250) null else "Systolic BP must be between 40 and 250 mmHg"
    }

    fun validateDiastolic(value: Int): String? {
        return if (value in 20..150) null else "Diastolic BP must be between 20 and 150 mmHg"
    }
}

