package com.thept.app.presentation.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.repository.ExerciseRepository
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
    val isSaving: Boolean = false,

    val error: String? = null
)

class ExerciseViewModel(
    private val addExerciseUseCase: AddExerciseUseCase,
    private val getDailyExercisesUseCase: GetDailyExercisesUseCase,
    private val getWeeklyExerciseSummaryUseCase: GetWeeklyExerciseSummaryUseCase,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()
    private var allExercises: List<Exercise> = emptyList()

    init {
        loadExerciseData()
    }

    fun loadExerciseData() {
        viewModelScope.launch {
            getDailyExercisesUseCase().collect { exercises ->
                allExercises = exercises
                val filtered = filteredExercises()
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
        _uiState.value = _uiState.value.copy(selectedCategory = category, todayExercises = filteredExercises(category))
    }

    private fun filteredExercises(category: ExerciseCategory? = _uiState.value.selectedCategory) =
        category?.let { selected -> allExercises.filter { it.category == selected } } ?: allExercises

    fun deleteExercise(id: Long) {
        viewModelScope.launch {
            runCatching { exerciseRepository.deleteExercise(id) }
                .onFailure { error -> _uiState.value = _uiState.value.copy(error = error.message ?: "Could not delete this activity") }
        }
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

    fun applyExerciseTemplate(name: String, category: ExerciseCategory, durationMinutes: Int) {
        _uiState.value = _uiState.value.copy(
            addExerciseName = name,
            addExerciseCategory = category,
            addExerciseDuration = durationMinutes.toString(),
            addExerciseError = null
        )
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
        if (state.isSaving) return
        val duration = state.addExerciseDuration.toIntOrNull()

        if (state.addExerciseName.isBlank()) {
            _uiState.value = state.copy(addExerciseError = "Please enter an exercise name")
            return
        }
        if (duration == null || duration !in 1..600) {
            _uiState.value = state.copy(addExerciseError = "Enter a duration from 1 to 600 minutes")
            return
        }

        fun parseOptionalInt(value: String): Int? = if (value.isBlank()) 0 else value.toIntOrNull()?.takeIf { it >= 0 }
        val calories = parseOptionalInt(state.addExerciseCalories)
        val sets = parseOptionalInt(state.addExerciseSets)
        val reps = parseOptionalInt(state.addExerciseReps)
        if (calories == null || sets == null || reps == null) {
            _uiState.value = state.copy(addExerciseError = "Calories, sets and reps must be non-negative whole numbers")
            return
        }

        _uiState.value = state.copy(isSaving = true)
        viewModelScope.launch {
            val exercise = Exercise(
                name = state.addExerciseName.trim(),
                category = state.addExerciseCategory,
                durationMinutes = duration,
                caloriesBurned = calories,
                sets = sets.takeIf { state.addExerciseSets.isNotBlank() },
                reps = reps.takeIf { state.addExerciseReps.isNotBlank() },
                date = LocalDate.now()
            )

            val result = addExerciseUseCase(exercise)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showAddSheet = false, isSaving = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        addExerciseError = error.message ?: "Failed to save",
                        isSaving = false
                    )
                }
            )
        }
    }
}
