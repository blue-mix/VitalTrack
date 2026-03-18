package com.bluemix.vitals.domain.usecase.vitals

import com.bluemix.vitals.domain.model.BloodPressure
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.model.VitalEvaluator
import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.domain.repository.VitalRecordRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Use Case: Add a new vital record
 *
 * Business logic:
 * 1. Validate all vital measurements
 * 2. Evaluate vitals using rule engine (age/gender specific)
 * 3. Create vital record with alert statuses
 * 4. Save to repository
 */
class AddVitalRecordUseCase(
    private val vitalRecordRepository: VitalRecordRepository
) {
    /**
     * Execute the use case
     *
     * @param patient The patient for whom vitals are being recorded
     * @param temperature Temperature in °F
     * @param pulse Pulse in bpm
     * @param respiratoryRate Respiratory rate in breaths/min
     * @param spo2 SpO2 percentage
     * @param systolic Systolic blood pressure in mmHg
     * @param diastolic Diastolic blood pressure in mmHg
     * @return Result with record ID, validation errors, or evaluation result
     */
    suspend operator fun invoke(
        patient: Patient,
        temperature: Double,
        pulse: Int,
        respiratoryRate: Int,
        spo2: Int,
        systolic: Int,
        diastolic: Int
    ): AddVitalResult {
        // Step 1: Evaluate vitals using rule engine
        val evaluation = VitalEvaluator.evaluateVitals(
            patient = patient,
            temperature = temperature,
            pulse = pulse,
            respiratoryRate = respiratoryRate,
            spo2 = spo2,
            systolic = systolic,
            diastolic = diastolic
        )

        // Step 2: Check if hard validation passed
        if (!evaluation.isValid) {
            return AddVitalResult.ValidationError(evaluation.validationErrors)
        }

        // Step 3: Create vital record with evaluated statuses
        val vitalRecord = VitalRecord(
            id = 0, // Auto-generated
            patientId = patient.id,
            timestamp = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
            temperature = temperature,
            pulse = pulse,
            respiratoryRate = respiratoryRate,
            spo2 = spo2,
            bloodPressure = BloodPressure(systolic, diastolic),
            vitalStatus = evaluation.vitalStatus!!
        )

        // Step 4: Get evaluation summary for user feedback
        val evaluationSummary = VitalEvaluator.getEvaluationSummary(
            patient, temperature, pulse, respiratoryRate, spo2, systolic, diastolic
        )

        // Step 5: Save to repository
        return vitalRecordRepository.addVitalRecord(vitalRecord)
            .fold(
                onSuccess = { recordId ->
                    AddVitalResult.Success(
                        recordId = recordId,
                        vitalRecord = vitalRecord,
                        evaluationSummary = evaluationSummary
                    )
                },
                onFailure = { error ->
                    AddVitalResult.Error(error.message ?: "Unknown error")
                }
            )
    }

    /**
     * Validate individual vital in real-time (for UI input validation)
     */
    fun validateTemperature(value: Double): String? {
        return VitalEvaluator.validateTemperature(value)
    }

    fun validatePulse(value: Int): String? {
        return VitalEvaluator.validatePulse(value)
    }

    fun validateRespiratoryRate(value: Int): String? {
        return VitalEvaluator.validateRespiratoryRate(value)
    }

    fun validateSpo2(value: Int): String? {
        return VitalEvaluator.validateSpo2(value)
    }

    fun validateSystolic(value: Int): String? {
        return VitalEvaluator.validateSystolic(value)
    }

    fun validateDiastolic(value: Int): String? {
        return VitalEvaluator.validateDiastolic(value)
    }
}

/**
 * Result of adding a vital record
 */
sealed class AddVitalResult {
    /**
     * Success - Record saved successfully
     */
    data class Success(
        val recordId: Long,
        val vitalRecord: VitalRecord,
        val evaluationSummary: List<VitalEvaluator.EvaluationSummary>
    ) : AddVitalResult()

    /**
     * Validation Error - Hard validation failed
     */
    data class ValidationError(
        val errors: List<String>
    ) : AddVitalResult()

    /**
     * Error - Database or other error
     */
    data class Error(
        val message: String
    ) : AddVitalResult()
}