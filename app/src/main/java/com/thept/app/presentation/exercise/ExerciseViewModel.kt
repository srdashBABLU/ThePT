package com.thept.app.presentation.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.usecase.exercise.AddExerciseUseCase
import com.thept.app.domain.usecase.exercise.GetDailyExercisesUseCase
import com.thept.app.domain.usecase.exercise.GetWeeklyExerciseSummaryUseCase
import com.thept.app.domain.usecase.exercise.WeeklyExerciseSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * UI state for the Exercise Tracker screen.
 */
data class ExerciseUiState(
    val isLoading: Boolean = true,
    val todayExercises: List<Exercise> = emptyList(),
    val totalMinutes: Int = 0,
    val totalCaloriesBurned: Int = 0,
    val selectedCategory: ExerciseCategory? = null, // null = all
    val weeklySummary: WeeklyExerciseSummary? = null,

    // Add exercise sheet
    val showAddSheet: Boolean = false,
    val addExerciseName: String = "",
    val addExerciseCategory: ExerciseCategory = ExerciseCategory.CARDIO,
    val addExerciseDuration: String = "",
    val addExerciseCalories: String = "",
    val addExerciseSets: String = "",
    val addExerciseReps: String = "",
    val addExerciseError: String? = null,

    val error: String? = null
)

class ExerciseViewModel(
    private val addExerciseUseCase: AddExerciseUseCase,
    private val getDailyExercisesUseCase: GetDailyExercisesUseCase,
    private val getWeeklyExerciseSummaryUseCase: GetWeeklyExerciseSummaryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    init {
        loadExerciseData()
    }

    fun loadExerciseData() {
        viewModelScope.launch {
            getDailyExercisesUseCase().collect { exercises ->
                val filtered = _uiState.value.selectedCategory?.let { cat ->
                    exercises.filter { it.category == cat }
                } ?: exercises

                _uiState.value = _uiState.value.copy(
                    todayExercises = filtered,
                    totalMinutes = exercises.sumOf { it.durationMinutes },
                    totalCaloriesBurned = exercises.sumOf { it.caloriesBurned },
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            getWeeklyExerciseSummaryUseCase().collect { summary ->
                _uiState.value = _uiState.value.copy(weeklySummary = summary)
            }
        }
    }

    fun selectCategory(category: ExerciseCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        loadExerciseData()
    }

    fun showAddExerciseSheet() {
        _uiState.value = _uiState.value.copy(
            showAddSheet = true,
            addExerciseName = "",
            addExerciseCategory = ExerciseCategory.CARDIO,
            addExerciseDuration = "",
            addExerciseCalories = "",
            addExerciseSets = "",
            addExerciseReps = "",
            addExerciseError = null
        )
    }

    fun hideAddExerciseSheet() {
        _uiState.value = _uiState.value.copy(showAddSheet = false)
    }

    fun updateExerciseName(name: String) {
        _uiState.value = _uiState.value.copy(addExerciseName = name, addExerciseError = null)
    }

    fun updateExerciseCategory(category: ExerciseCategory) {
        _uiState.value = _uiState.value.copy(addExerciseCategory = category)
    }

    fun updateExerciseDuration(duration: String) {
        _uiState.value = _uiState.value.copy(addExerciseDuration = duration, addExerciseError = null)
    }

    fun updateExerciseCalories(calories: String) {
        _uiState.value = _uiState.value.copy(addExerciseCalories = calories)
    }

    fun updateExerciseSets(sets: String) {
        _uiState.value = _uiState.value.copy(addExerciseSets = sets)
    }

    fun updateExerciseReps(reps: String) {
        _uiState.value = _uiState.value.copy(addExerciseReps = reps)
    }

    fun saveExercise() {
        val state = _uiState.value
        val duration = state.addExerciseDuration.toIntOrNull()

        if (state.addExerciseName.isBlank()) {
            _uiState.value = state.copy(addExerciseError = "Please enter an exercise name")
            return
        }
        if (duration == null || duration <= 0) {
            _uiState.value = state.copy(addExerciseError = "Please enter a valid duration")
            return
        }

        viewModelScope.launch {
            val exercise = Exercise(
                name = state.addExerciseName.trim(),
                category = state.addExerciseCategory,
                durationMinutes = duration,
                caloriesBurned = state.addExerciseCalories.toIntOrNull() ?: 0,
                sets = state.addExerciseSets.toIntOrNull(),
                reps = state.addExerciseReps.toIntOrNull(),
                date = LocalDate.now()
            )

            val result = addExerciseUseCase(exercise)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showAddSheet = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        addExerciseError = error.message ?: "Failed to save"
                    )
                }
            )
        }
    }
}
