package com.bluemix.vitals.presentation.vitalrecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluemix.vitals.core.utils.evaluateDiastolicPreview
import com.bluemix.vitals.core.utils.evaluatePulsePreview
import com.bluemix.vitals.core.utils.evaluateRespRatePreview
import com.bluemix.vitals.core.utils.evaluateSpo2Preview
import com.bluemix.vitals.core.utils.evaluateSystolicPreview
import com.bluemix.vitals.core.utils.evaluateTemperaturePreview
import com.bluemix.vitals.domain.model.AlertSeverity
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.model.VitalEvaluator
import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
import com.bluemix.vitals.domain.usecase.vitals.AddVitalRecordUseCase
import com.bluemix.vitals.domain.usecase.vitals.AddVitalResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for Add Vital Record screen
 */
data class AddVitalUiState(
    // Patient context
    val patient: Patient? = null,

    // Form fields (String so TextFields work naturally)
    val temperatureText: String = "",
    val pulseText: String = "",
    val respiratoryRateText: String = "",
    val spo2Text: String = "",
    val systolicText: String = "",
    val diastolicText: String = "",

    // Hard validation errors (shown in red under field)
    val temperatureError: String? = null,
    val pulseError: String? = null,
    val respiratoryRateError: String? = null,
    val spo2Error: String? = null,
    val systolicError: String? = null,
    val diastolicError: String? = null,

    // Live severity preview (shown as badge while typing)
    val temperaturePreview: AlertSeverity? = null,
    val pulsePreview: AlertSeverity? = null,
    val respiratoryRatePreview: AlertSeverity? = null,
    val spo2Preview: AlertSeverity? = null,
    val systolicPreview: AlertSeverity? = null,
    val diastolicPreview: AlertSeverity? = null,

    // Submission state
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val savedRecordId: Long? = null,
    val submissionError: String? = null,

    // Post-save evaluation summary dialog
    val showEvaluationResult: Boolean = false,
    val evaluationSummary: List<VitalEvaluator.EvaluationSummary> = emptyList()
) {
    val isFormValid: Boolean
        get() = listOf(
            temperatureError, pulseError, respiratoryRateError,
            spo2Error, systolicError, diastolicError
        ).all { it == null } &&
                temperatureText.isNotBlank() && pulseText.isNotBlank() &&
                respiratoryRateText.isNotBlank() && spo2Text.isNotBlank() &&
                systolicText.isNotBlank() && diastolicText.isNotBlank()
}

/**
 * ViewModel for Add Vital Record Screen
 *
 * Responsibilities:
 * - Hold form state for all vital inputs
 * - Real-time hard validation per field
 * - Preview clinical severity while user types
 * - Submit vitals through the rule engine
 * - Surface evaluation summary after save
 */
class AddVitalRecordViewModel(
    private val addVitalRecordUseCase: AddVitalRecordUseCase,
    private val getPatientsUseCase: GetPatientsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddVitalUiState())
    val uiState: StateFlow<AddVitalUiState> = _uiState.asStateFlow()

    // ========== Initialization ==========

    fun loadPatient(patientId: Long) {
        viewModelScope.launch {
            val patient = getPatientsUseCase
                .getPatientById(patientId)
                .filterNotNull()
                .first()
            _uiState.update { it.copy(patient = patient) }
        }
    }

    // ========== Form Field Events ==========

    fun onTemperatureChange(value: String) {
        val error = value.toDoubleOrNull()
            ?.let { addVitalRecordUseCase.validateTemperature(it) }
            ?: if (value.isNotEmpty()) "Enter a valid number" else null

        val preview = if (error == null && value.isNotEmpty()) {
            _uiState.value.patient?.let { patient ->
                value.toDoubleOrNull()?.let { temp ->
                    VitalEvaluator.evaluateTemperaturePreview(patient, temp)
                }
            }
        } else null

        _uiState.update {
            it.copy(
                temperatureText = value,
                temperatureError = error,
                temperaturePreview = preview
            )
        }
    }

    fun onPulseChange(value: String) {
        val error = value.toIntOrNull()
            ?.let { addVitalRecordUseCase.validatePulse(it) }
            ?: if (value.isNotEmpty()) "Enter a valid number" else null

        val preview = if (error == null && value.isNotEmpty()) {
            _uiState.value.patient?.let { patient ->
                value.toIntOrNull()?.let { pulse ->
                    VitalEvaluator.evaluatePulsePreview(patient, pulse)
                }
            }
        } else null

        _uiState.update {
            it.copy(
                pulseText = value,
                pulseError = error,
                pulsePreview = preview
            )
        }
    }

    fun onRespiratoryRateChange(value: String) {
        val error = value.toIntOrNull()
            ?.let { addVitalRecordUseCase.validateRespiratoryRate(it) }
            ?: if (value.isNotEmpty()) "Enter a valid number" else null

        val preview = if (error == null && value.isNotEmpty()) {
            _uiState.value.patient?.let { patient ->
                value.toIntOrNull()?.let { rr ->
                    VitalEvaluator.evaluateRespRatePreview(patient, rr)
                }
            }
        } else null

        _uiState.update {
            it.copy(
                respiratoryRateText = value,
                respiratoryRateError = error,
                respiratoryRatePreview = preview
            )
        }
    }

    fun onSpo2Change(value: String) {
        val error = value.toIntOrNull()
            ?.let { addVitalRecordUseCase.validateSpo2(it) }
            ?: if (value.isNotEmpty()) "Enter a valid number" else null

        val preview = if (error == null && value.isNotEmpty()) {
            _uiState.value.patient?.let { patient ->
                value.toIntOrNull()?.let { spo2 ->
                    VitalEvaluator.evaluateSpo2Preview(patient, spo2)
                }
            }
        } else null

        _uiState.update {
            it.copy(
                spo2Text = value,
                spo2Error = error,
                spo2Preview = preview
            )
        }
    }

    fun onSystolicChange(value: String) {
        val error = value.toIntOrNull()
            ?.let { addVitalRecordUseCase.validateSystolic(it) }
            ?: if (value.isNotEmpty()) "Enter a valid number" else null

        val preview = if (error == null && value.isNotEmpty()) {
            _uiState.value.patient?.let { patient ->
                val diastolic = _uiState.value.diastolicText.toIntOrNull()
                if (diastolic != null) {
                    value.toIntOrNull()?.let { sys ->
                        VitalEvaluator.evaluateSystolicPreview(patient, sys)
                    }
                } else null
            }
        } else null

        _uiState.update {
            it.copy(
                systolicText = value,
                systolicError = error,
                systolicPreview = preview
            )
        }
    }

    fun onDiastolicChange(value: String) {
        val error = value.toIntOrNull()
            ?.let { addVitalRecordUseCase.validateDiastolic(it) }
            ?: if (value.isNotEmpty()) "Enter a valid number" else null

        val preview = if (error == null && value.isNotEmpty()) {
            _uiState.value.patient?.let { patient ->
                value.toIntOrNull()?.let { dia ->
                    VitalEvaluator.evaluateDiastolicPreview(patient, dia)
                }
            }
        } else null

        _uiState.update {
            it.copy(
                diastolicText = value,
                diastolicError = error,
                diastolicPreview = preview
            )
        }
    }

    // ========== Submission ==========

    fun onSubmit() {
        val state = _uiState.value
        val patient = state.patient ?: return

        // Parse all values — trigger field errors for any blank/invalid
        val temperature = state.temperatureText.toDoubleOrNull()
        val pulse = state.pulseText.toIntOrNull()
        val respiratoryRate = state.respiratoryRateText.toIntOrNull()
        val spo2 = state.spo2Text.toIntOrNull()
        val systolic = state.systolicText.toIntOrNull()
        val diastolic = state.diastolicText.toIntOrNull()

        // Mark fields as touched to show errors
        _uiState.update {
            it.copy(
                temperatureError = if (temperature == null) "Temperature is required" else it.temperatureError,
                pulseError = if (pulse == null) "Pulse is required" else it.pulseError,
                respiratoryRateError = if (respiratoryRate == null) "Respiratory rate is required" else it.respiratoryRateError,
                spo2Error = if (spo2 == null) "SpO₂ is required" else it.spo2Error,
                systolicError = if (systolic == null) "Systolic BP is required" else it.systolicError,
                diastolicError = if (diastolic == null) "Diastolic BP is required" else it.diastolicError
            )
        }

        // Abort if any value couldn't be parsed
        if (temperature == null || pulse == null || respiratoryRate == null ||
            spo2 == null || systolic == null || diastolic == null
        ) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }

            when (val result = addVitalRecordUseCase(
                patient = patient,
                temperature = temperature,
                pulse = pulse,
                respiratoryRate = respiratoryRate,
                spo2 = spo2,
                systolic = systolic,
                diastolic = diastolic
            )) {
                is AddVitalResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSuccess = true,
                            savedRecordId = result.recordId,
                            evaluationSummary = result.evaluationSummary,
                            showEvaluationResult = true
                        )
                    }
                }

                is AddVitalResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submissionError = result.errors.joinToString("\n")
                        )
                    }
                }

                is AddVitalResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submissionError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onEvaluationResultDismissed() {
        _uiState.update {
            it.copy(
                showEvaluationResult = false,
                isSuccess = false
            )
        }
    }

    fun onSuccessNavigated() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    fun onSubmissionErrorShown() {
        _uiState.update { it.copy(submissionError = null) }
    }
}

