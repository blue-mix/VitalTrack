package com.bluemix.vitals.presentation.patient.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.model.VitalRecord
import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
import com.bluemix.vitals.domain.usecase.vitals.GetVitalRecordsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * ViewModel for Patient Detail Screen
 *
 * Responsibilities:
 * - Load patient info
 * - Load patient's vital record history
 * - Support tab switching (All / Today / This Week)
 */
class PatientDetailViewModel(
    private val getPatientsUseCase: GetPatientsUseCase,
    private val getVitalRecordsUseCase: GetVitalRecordsUseCase
) : ViewModel() {

    private val _patientId = MutableStateFlow<Long?>(null)

    private val _uiState = MutableStateFlow(PatientDetailUiState())
    val uiState: StateFlow<PatientDetailUiState> = _uiState.asStateFlow()

    // Combined state from patient + vital records flows
    val screenState: StateFlow<PatientDetailScreenState> = combine(
        _patientId,
        _uiState
    ) { patientId, uiState ->
        PatientDetailScreenState(
            patientId = patientId,
            selectedTab = uiState.selectedTab
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PatientDetailScreenState()
    )

    // ========== Initialization ==========

    fun loadPatient(patientId: Long) {
        _patientId.value = patientId
    }

    fun getPatient(patientId: Long): StateFlow<Patient?> {
        return getPatientsUseCase
            .getPatientById(patientId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )
    }

    fun getVitalRecords(patientId: Long): StateFlow<List<VitalRecord>> {
        val tab = _uiState.value.selectedTab
        val flow = when (tab) {
            VitalHistoryTab.ALL -> getVitalRecordsUseCase.getVitalRecordsByPatient(patientId)
            VitalHistoryTab.TODAY -> getVitalRecordsUseCase.getTodayVitalRecords(patientId)
            VitalHistoryTab.THIS_WEEK -> getVitalRecordsUseCase.getVitalRecordsThisWeek(patientId)
        }
        return flow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }

    fun getLatestVitalRecord(patientId: Long): StateFlow<VitalRecord?> {
        return getVitalRecordsUseCase
            .getLatestVitalRecord(patientId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )
    }

    // ========== Tab Events ==========

    fun onTabSelected(tab: VitalHistoryTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }
}

/**
 * Tabs for vital record history filter
 */
enum class VitalHistoryTab(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    ALL("All")
}

/**
 * Internal UI state
 */
data class PatientDetailUiState(
    val selectedTab: VitalHistoryTab = VitalHistoryTab.TODAY
)

/**
 * Combined screen state
 */
data class PatientDetailScreenState(
    val patientId: Long? = null,
    val selectedTab: VitalHistoryTab = VitalHistoryTab.TODAY
)