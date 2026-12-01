package com.thept.app.presentation.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.Weight
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.domain.usecase.weight.AddWeightUseCase
import com.thept.app.domain.usecase.weight.GetWeightHistoryUseCase
import com.thept.app.domain.usecase.weight.GetWeightPredictionUseCase
import com.thept.app.domain.repository.WeightRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * UI state for the Weight Tracker screen.
 */
data class WeightUiState(
    val isLoading: Boolean = true,
    val weightHistory: List<Weight> = emptyList(),
    val currentWeight: Double? = null,
    val prediction: WeightPrediction? = null,
    val selectedPeriod: WeightPeriod = WeightPeriod.ALL_TIME,
    val selectedFrequency: WeightFrequency = WeightFrequency.WEEKLY,
    val showAddSheet: Boolean = false,
    val addWeightValue: String = "",
    val addWeightNote: String = "",
    val addWeightError: String? = null,
    val isSaving: Boolean = false,
    val error: String? = null
)

enum class WeightPeriod(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7D"),
    THIRTY_DAYS(30, "30D"),
    NINETY_DAYS(90, "90D"),
    ONE_YEAR(365, "1Y"),
    THREE_YEARS(1095, "3Y"),
    FIVE_YEARS(1825, "5Y"),
    ALL_TIME(36500, "All")
}

enum class WeightFrequency(val label: String, val stepDays: Int) {
    DAILY("Daily", 1), WEEKLY("Weekly", 7), MONTHLY("Monthly", 30)
}

class WeightViewModel(
    private val addWeightUseCase: AddWeightUseCase,
    private val getWeightHistoryUseCase: GetWeightHistoryUseCase,
    private val getWeightPredictionUseCase: GetWeightPredictionUseCase,
    private val weightRepository: WeightRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeightUiState())
    val uiState: StateFlow<WeightUiState> = _uiState.asStateFlow()
    private var historyJob: Job? = null

    init {
        loadWeightData()
        loadPrediction()
    }

    fun loadWeightData() {
        val period = _uiState.value.selectedPeriod
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            getWeightHistoryUseCase(period.days).collect { weights ->
                _uiState.value = _uiState.value.copy(
                    weightHistory = weights,
                    currentWeight = weights.lastOrNull()?.weightKg,
                    isLoading = false
                )
            }
        }

    }

    fun selectPeriod(period: WeightPeriod) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period, isLoading = true)
        loadWeightData()
    }

    fun selectFrequency(frequency: WeightFrequency) {
        _uiState.value = _uiState.value.copy(selectedFrequency = frequency)
    }

    fun loadPrediction() {
        viewModelScope.launch {
            getWeightPredictionUseCase(30, 7).collect { prediction ->
                _uiState.value = _uiState.value.copy(prediction = prediction)
            }
        }
    }

    fun showAddWeightSheet() {
        _uiState.value = _uiState.value.copy(
            showAddSheet = true,
            addWeightValue = "",
            addWeightNote = "",
            addWeightError = null
        )
    }

    fun hideAddWeightSheet() {
        _uiState.value = _uiState.value.copy(showAddSheet = false)
    }

    fun updateAddWeightValue(value: String) {
        _uiState.value = _uiState.value.copy(addWeightValue = value, addWeightError = null)
    }

    fun updateAddWeightNote(note: String) {
        _uiState.value = _uiState.value.copy(addWeightNote = note)
    }

    fun saveWeight() {
        val state = _uiState.value
        if (state.isSaving) return
        val weightStr = state.addWeightValue
        val note = state.addWeightNote
        val weightKg = weightStr.toDoubleOrNull()

        if (weightKg == null || !weightKg.isFinite()) {
            _uiState.value = _uiState.value.copy(addWeightError = "Please enter a valid weight")
            return
        }

        _uiState.value = state.copy(isSaving = true)
        viewModelScope.launch {
            val result = addWeightUseCase(
                Weight(
                    weightKg = weightKg,
                    date = LocalDate.now(),
                    note = note
                )
            )

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showAddSheet = false, isSaving = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        addWeightError = error.message ?: "Failed to save weight",
                        isSaving = false
                    )
                }
            )
        }
    }

    fun deleteWeight(weightId: Long) {
        viewModelScope.launch {
            runCatching { weightRepository.deleteWeight(weightId) }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message ?: "Could not delete this entry")
                }
        }
    }
}
