package com.bluemix.vitals.presentation.patient.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.usecase.patient.DeletePatientUseCase
import com.bluemix.vitals.domain.usecase.patient.DeletionRequiresConfirmationException
import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Patient List Screen
 *
 * Responsibilities:
 * - Load and display all patients
 * - Handle search functionality
 * - Handle patient deletion with confirmation
 */
class PatientListViewModel(
    private val getPatientsUseCase: GetPatientsUseCase,
    private val deletePatientUseCase: DeletePatientUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatientListUiState())
    val uiState: StateFlow<PatientListUiState> = _uiState.asStateFlow()

    // Search query as a separate flow for debouncing
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Reactive patient list — updates automatically when search query changes
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val patients: StateFlow<List<Patient>> = _searchQuery
        .debounce(300L)
        .flatMapLatest { query ->
            getPatientsUseCase.searchPatients(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ========== Events ==========

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    /**
     * First attempt — shows confirmation dialog if patient has records
     */
    fun onDeletePatientClick(patientId: Long) {
        viewModelScope.launch {
            deletePatientUseCase(patientId, confirmDeletion = false)
                .onSuccess {
                    _uiState.update { it.copy(userMessage = "Patient deleted successfully") }
                }
                .onFailure { error ->
                    if (error is DeletionRequiresConfirmationException) {
                        // Show confirmation dialog with record count
                        val count = deletePatientUseCase.getVitalRecordCount(patientId)
                        _uiState.update {
                            it.copy(
                                pendingDeletePatientId = patientId,
                                deleteConfirmationMessage =
                                    "This patient has $count vital record(s). " +
                                            "Deleting will permanently remove all records. Continue?"
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(userMessage = error.message ?: "Failed to delete patient")
                        }
                    }
                }
        }
    }

    /**
     * User confirmed deletion from dialog
     */
    fun onDeleteConfirmed() {
        val patientId = _uiState.value.pendingDeletePatientId ?: return
        viewModelScope.launch {
            deletePatientUseCase(patientId, confirmDeletion = true)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            pendingDeletePatientId = null,
                            deleteConfirmationMessage = null,
                            userMessage = "Patient and all records deleted"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            pendingDeletePatientId = null,
                            deleteConfirmationMessage = null,
                            userMessage = error.message ?: "Failed to delete patient"
                        )
                    }
                }
        }
    }

    /**
     * User dismissed the delete confirmation dialog
     */
    fun onDeleteDismissed() {
        _uiState.update {
            it.copy(
                pendingDeletePatientId = null,
                deleteConfirmationMessage = null
            )
        }
    }

    fun onUserMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }
}

/**
 * UI state for Patient List screen
 */
data class PatientListUiState(
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val pendingDeletePatientId: Long? = null,
    val deleteConfirmationMessage: String? = null
) {
    val showDeleteConfirmation: Boolean
        get() = pendingDeletePatientId != null
}