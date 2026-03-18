//package com.bluemix.vitals.presentation.patient.vm
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.bluemix.vitals.domain.model.Gender
//import com.bluemix.vitals.domain.usecase.patient.AddPatientUseCase
//import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
//import com.bluemix.vitals.domain.usecase.patient.UpdatePatientUseCase
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.filterNotNull
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.flow.update
//import kotlinx.coroutines.launch
//
///**
// * ViewModel for Add / Edit Patient Screen
// *
// * Responsibilities:
// * - Handle form field state
// * - Validate input in real-time
// * - Submit new or updated patient
// */
//class AddEditPatientViewModel(
//    private val addPatientUseCase: AddPatientUseCase,
//    private val updatePatientUseCase: UpdatePatientUseCase,
//    private val getPatientsUseCase: GetPatientsUseCase
//) : ViewModel() {
//
//    private val _uiState = MutableStateFlow(AddEditPatientUiState())
//    val uiState: StateFlow<AddEditPatientUiState> = _uiState.asStateFlow()
//
//    // ========== Init for Edit Mode ==========
//
//    /**
//     * Load an existing patient to populate the form (edit mode)
//     */
//    fun loadPatient(patientId: Long) {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//            val patient = getPatientsUseCase
//                .getPatientById(patientId)
//                .filterNotNull()
//                .first()
//
//            _uiState.update {
//                it.copy(
//                    isLoading = false,
//                    isEditMode = true,
//                    patientId = patient.id,
//                    patientUuid = patient.uuid,
//                    uhid = patient.uhid,
//                    name = patient.name,
//                    gender = patient.gender,
//                    ageText = patient.age.toString(),
//                    mobile = patient.mobile ?: ""
//                )
//            }
//        }
//    }
//
//    // ========== Form Field Events ==========
//
//    fun onUhidChange(value: String) {
//        _uiState.update {
//            it.copy(
//                uhid = value,
//                uhidError = validateUhid(value)
//            )
//        }
//    }
//
//    fun onNameChange(value: String) {
//        _uiState.update {
//            it.copy(
//                name = value,
//                nameError = validateName(value)
//            )
//        }
//    }
//
//    fun onGenderChange(value: Gender) {
//        _uiState.update { it.copy(gender = value) }
//    }
//
//    fun onAgeChange(value: String) {
//        _uiState.update {
//            it.copy(
//                ageText = value,
//                ageError = validateAge(value)
//            )
//        }
//    }
//
//    fun onMobileChange(value: String) {
//        _uiState.update {
//            it.copy(
//                mobile = value,
//                mobileError = validateMobile(value)
//            )
//        }
//    }
//
//    // ========== Submission ==========
//
//    fun onSubmit() {
//        // Run full validation before submit
//        val state = _uiState.value
//        val uhidError = validateUhid(state.uhid)
//        val nameError = validateName(state.name)
//        val ageError = validateAge(state.ageText)
//        val mobileError = validateMobile(state.mobile)
//
//        // Update all field errors at once
//        _uiState.update {
//            it.copy(
//                uhidError = uhidError,
//                nameError = nameError,
//                ageError = ageError,
//                mobileError = mobileError
//            )
//        }
//
//        // Abort if any field is invalid
//        if (listOf(uhidError, nameError, ageError, mobileError).any { it != null }) return
//
//        viewModelScope.launch {
//            _uiState.update { it.copy(isSubmitting = true) }
//
//            val currentState = _uiState.value
//            val age = currentState.ageText.toInt()
//            val mobile = currentState.mobile.trim().takeIf { it.isNotEmpty() }
//
//            val result = if (currentState.isEditMode) {
//                updatePatientUseCase(
//                    patientId = currentState.patientId!!,
//                    uhid = currentState.uhid.trim(),
//                    name = currentState.name.trim(),
//                    gender = currentState.gender,
//                    age = age,
//                    mobile = mobile,
//                    uuid = currentState.patientUuid!!
//                )
//            } else {
//                addPatientUseCase(
//                    uhid = currentState.uhid.trim(),
//                    name = currentState.name.trim(),
//                    gender = currentState.gender,
//                    age = age,
//                    mobile = mobile
//                )
//            }
//
//            result
//                .onSuccess {
//                    _uiState.update {
//                        it.copy(
//                            isSubmitting = false,
//                            isSuccess = true
//                        )
//                    }
//                }
//                .onFailure { error ->
//                    val message = error.message ?: "An unknown error occurred"
//                    // Surface UHID duplicate errors back to the field
//                    _uiState.update {
//                        it.copy(
//                            isSubmitting = false,
//                            uhidError = if (message.contains(
//                                    "UHID",
//                                    ignoreCase = true
//                                )
//                            ) message else null,
//                            submissionError = if (!message.contains(
//                                    "UHID",
//                                    ignoreCase = true
//                                )
//                            ) message else null
//                        )
//                    }
//                }
//        }
//    }
//
//    fun onSuccessHandled() {
//        _uiState.update { it.copy(isSuccess = false) }
//    }
//
//    fun onSubmissionErrorShown() {
//        _uiState.update { it.copy(submissionError = null) }
//    }
//
//    // ========== Validation Helpers ==========
//
//    private fun validateUhid(value: String): String? = when {
//        value.isBlank() -> "UHID is required"
//        value.trim().length < 3 -> "UHID must be at least 3 characters"
//        else -> null
//    }
//
//    private fun validateName(value: String): String? = when {
//        value.isBlank() -> "Name is required"
//        value.trim().length < 2 -> "Name must be at least 2 characters"
//        else -> null
//    }
//
//    private fun validateAge(value: String): String? {
//        val age = value.toIntOrNull()
//        return when {
//            value.isBlank() -> "Age is required"
//            age == null -> "Age must be a valid number"
//            age <= 0 -> "Age must be greater than 0"
//            age > 150 -> "Age must be less than 150"
//            else -> null
//        }
//    }
//
//    private fun validateMobile(value: String): String? {
//        if (value.isBlank()) return null // Mobile is optional
//        val cleaned = value.replace(Regex("[\\s\\-()]"), "")
//        return if (!cleaned.matches(Regex("^\\+?[0-9]{10,15}$"))) {
//            "Invalid mobile number format"
//        } else null
//    }
//}
//
///**
// * UI state for Add/Edit Patient screen
// */
//data class AddEditPatientUiState(
//    // Mode
//    val isEditMode: Boolean = false,
//    val patientId: Long? = null,
//    val patientUuid: String? = null,
//
//    // Form fields
//    val uhid: String = "",
//    val name: String = "",
//    val gender: Gender = Gender.MALE,
//    val ageText: String = "",
//    val mobile: String = "",
//
//    // Field errors
//    val uhidError: String? = null,
//    val nameError: String? = null,
//    val ageError: String? = null,
//    val mobileError: String? = null,
//
//    // Operation state
//    val isLoading: Boolean = false,
//    val isSubmitting: Boolean = false,
//    val isSuccess: Boolean = false,
//    val submissionError: String? = null
//) {
//    val isFormValid: Boolean
//        get() = listOf(uhidError, nameError, ageError, mobileError).all { it == null }
//                && uhid.isNotBlank()
//                && name.isNotBlank()
//                && ageText.isNotBlank()
//
//    val screenTitle: String
//        get() = if (isEditMode) "Edit Patient" else "Add Patient"
//
//    val submitButtonLabel: String
//        get() = when {
//            isSubmitting -> "Saving..."
//            isEditMode -> "Update Patient"
//            else -> "Add Patient"
//        }
//}
package com.bluemix.vitals.presentation.patient.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluemix.vitals.domain.model.Gender
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.usecase.patient.AddPatientUseCase
import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
import com.bluemix.vitals.domain.usecase.patient.UpdatePatientUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Add/Edit Patient Screen
 *
 * Dual mode:
 * - Add mode: patientId = null, UHID auto-generated on save
 * - Edit mode: patientId provided, UHID is read-only
 */
class AddEditPatientViewModel(
    private val addPatientUseCase: AddPatientUseCase,
    private val updatePatientUseCase: UpdatePatientUseCase,
    private val getPatientsUseCase: GetPatientsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditPatientUiState())
    val uiState: StateFlow<AddEditPatientUiState> = _uiState.asStateFlow()

    // Track if we're in edit mode
    private var editingPatient: Patient? = null

    // ========== Initialization ==========

    fun loadPatient(patientId: Long) {
        viewModelScope.launch {
            val patient = getPatientsUseCase
                .getPatientById(patientId)
                .filterNotNull()
                .first()

            editingPatient = patient

            _uiState.update {
                it.copy(
                    uhid = patient.uhid, // Show existing UHID in read-only mode
                    name = patient.name,
                    gender = patient.gender,
                    ageText = patient.age.toString(),
                    mobile = patient.mobile ?: ""
                )
            }
        }
    }

    // ========== Form Field Events ==========

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(
                name = value,
                nameError = validateName(value)
            )
        }
    }

    fun onGenderChange(value: Gender) {
        _uiState.update { it.copy(gender = value) }
    }

    fun onAgeChange(value: String) {
        _uiState.update {
            it.copy(
                ageText = value,
                ageError = validateAge(value)
            )
        }
    }

    fun onMobileChange(value: String) {
        _uiState.update {
            it.copy(
                mobile = value,
                mobileError = validateMobile(value)
            )
        }
    }

    // ========== Submit ==========

    fun onSubmit() {
        val state = _uiState.value

        // Re-validate all fields before submission
        val nameError = validateName(state.name)
        val ageError = validateAge(state.ageText)
        val mobileError = validateMobile(state.mobile)

        // Update all field errors
        _uiState.update {
            it.copy(
                nameError = nameError,
                ageError = ageError,
                mobileError = mobileError
            )
        }

        // Stop if any validation errors
        if (listOf(nameError, ageError, mobileError).any { it != null }) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }

            val currentState = _uiState.value
            val age = currentState.ageText.toIntOrNull() ?: return@launch

            val result = if (editingPatient != null) {
                // Update mode — preserve UHID and UUID
                val updatedPatient = editingPatient!!.copy(
                    name = currentState.name,
                    gender = currentState.gender,
                    age = age,
                    mobile = currentState.mobile.takeIf { it.isNotBlank() }
                )
                updatePatientUseCase(updatedPatient).map { }
            } else {
                // Add mode — UHID auto-generated
                addPatientUseCase(
                    name = currentState.name,
                    gender = currentState.gender,
                    age = age,
                    mobile = currentState.mobile.takeIf { it.isNotBlank() }
                ).map { }
            }

            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSuccess = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submissionError = error.message ?: "Failed to save patient"
                        )
                    }
                }
        }
    }

    fun onSuccessHandled() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    // ========== Validation ==========

    private fun validateName(value: String): String? {
        return when {
            value.isBlank() -> "Name is required"
            value.length < 2 -> "Name must be at least 2 characters"
            else -> null
        }
    }

    private fun validateAge(value: String): String? {
        val age = value.toIntOrNull()
        return when {
            value.isBlank() -> "Age is required"
            age == null -> "Enter a valid number"
            age <= 0 -> "Age must be greater than 0"
            age > 150 -> "Age must be less than 150"
            else -> null
        }
    }

    private fun validateMobile(value: String): String? {
        if (value.isBlank()) return null // Optional field
        val cleaned = value.replace(Regex("[\\s\\-()]"), "")
        return if (cleaned.matches(Regex("^\\+?[0-9]{10,15}$"))) null
        else "Enter a valid mobile number"
    }
}

/**
 * UI state for Add/Edit Patient screen
 */
data class AddEditPatientUiState(
    // Form fields
    val uhid: String = "", // Read-only in edit mode, auto-generated in add mode
    val name: String = "",
    val gender: Gender = Gender.MALE,
    val ageText: String = "",
    val mobile: String = "",

    // Field validation errors
    val nameError: String? = null,
    val ageError: String? = null,
    val mobileError: String? = null,

    // Operation state
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val submissionError: String? = null
) {
    val isFormValid: Boolean
        get() = listOf(nameError, ageError, mobileError).all { it == null }
                && name.isNotBlank()
                && ageText.isNotBlank()

    val screenTitle: String
        get() = if (uhid.isNotEmpty()) "Edit Patient" else "Add Patient"

    val submitButtonLabel: String
        get() = if (uhid.isNotEmpty()) "Update Patient" else "Add Patient"
}