package com.thept.app.presentation.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.Weight
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.domain.usecase.weight.AddWeightUseCase
import com.thept.app.domain.usecase.weight.GetWeightHistoryUseCase
import com.thept.app.domain.usecase.weight.GetWeightPredictionUseCase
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
    val selectedPeriod: WeightPeriod = WeightPeriod.THIRTY_DAYS,
    val showAddSheet: Boolean = false,
    val addWeightValue: String = "",
    val addWeightNote: String = "",
    val addWeightError: String? = null,
    val error: String? = null
)

enum class WeightPeriod(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7D"),
    THIRTY_DAYS(30, "30D"),
    NINETY_DAYS(90, "90D")
}

class WeightViewModel(
    private val addWeightUseCase: AddWeightUseCase,
    private val getWeightHistoryUseCase: GetWeightHistoryUseCase,
    private val getWeightPredictionUseCase: GetWeightPredictionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeightUiState())
    val uiState: StateFlow<WeightUiState> = _uiState.asStateFlow()

    init {
        loadWeightData()
    }

    fun loadWeightData() {
        val period = _uiState.value.selectedPeriod

        viewModelScope.launch {
            getWeightHistoryUseCase(period.days).collect { weights ->
                _uiState.value = _uiState.value.copy(
                    weightHistory = weights,
                    currentWeight = weights.lastOrNull()?.weightKg,
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            getWeightPredictionUseCase(30, 7).collect { prediction ->
                _uiState.value = _uiState.value.copy(prediction = prediction)
            }
        }
    }

    fun selectPeriod(period: WeightPeriod) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period, isLoading = true)
        loadWeightData()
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
        val weightStr = _uiState.value.addWeightValue
        val note = _uiState.value.addWeightNote
        val weightKg = weightStr.toDoubleOrNull()

        if (weightKg == null) {
            _uiState.value = _uiState.value.copy(addWeightError = "Please enter a valid weight")
            return
        }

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
                    _uiState.value = _uiState.value.copy(showAddSheet = false)
                    loadWeightData()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        addWeightError = error.message ?: "Failed to save weight"
                    )
                }
            )
        }
    }

    fun deleteWeight(weightId: Long) {
        viewModelScope.launch {
            // Deletion handled via repository
        }
    }
}
