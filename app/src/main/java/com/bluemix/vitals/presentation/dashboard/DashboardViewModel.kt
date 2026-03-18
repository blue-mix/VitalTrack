package com.bluemix.vitals.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluemix.vitals.domain.model.DashboardSummary
import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
import com.bluemix.vitals.domain.usecase.vitals.GetDashboardSummaryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * ViewModel for Dashboard Screen
 *
 * Responsibilities:
 * - Load dashboard summary for a patient (latest, best, worst)
 * - Provide patient selector for multi-patient navigation
 * - Handle loading and empty states
 */
class DashboardViewModel(
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase,
    private val getPatientsUseCase: GetPatientsUseCase
) : ViewModel() {

    private val _selectedPatientId = MutableStateFlow<Long?>(null)
    val selectedPatientId: StateFlow<Long?> = _selectedPatientId.asStateFlow()

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    // ========== Reactive Dashboard Summary ==========

    /**
     * Reacts to patient selection — loads summary automatically
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val dashboardSummary: StateFlow<DashboardSummary?> = _selectedPatientId
        .flatMapLatest { patientId ->
            if (patientId != null) {
                getDashboardSummaryUseCase(patientId)
            } else {
                flowOf(null)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    /**
     * Derived loading state — true until summary emits a value
     */
    val isLoading: StateFlow<Boolean> = dashboardSummary
        .map { it == null && _selectedPatientId.value != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    // ========== Events ==========

    fun selectPatient(patientId: Long) {
        _selectedPatientId.value = patientId
    }

    fun onRefresh() {
        // Re-emit same patient ID to trigger refresh
        val current = _selectedPatientId.value
        _selectedPatientId.value = null
        _selectedPatientId.value = current
    }

    fun onUserMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }
}

/**
 * UI state for Dashboard screen
 */
data class DashboardUiState(
    val userMessage: String? = null
)