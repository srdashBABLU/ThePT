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
import com.thept.app.domain.usecase.profile.GetUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * UI state for the Exercise Tracker screen.
 */
data class ExerciseUiState(
    val isLoading: Boolean = true,
    val todayExercises: List<Exercise> = emptyList(),
    val recentExercises: List<Exercise> = emptyList(),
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
    val addExerciseIntensity: ExerciseIntensity = ExerciseIntensity.MODERATE,
    val currentWeightKg: Double? = null,
    val exerciseSearchQuery: String = "",
    val selectedGuide: String? = null,
    val addExerciseSets: String = "",
    val addExerciseReps: String = "",
    val addExerciseError: String? = null,
    val isSaving: Boolean = false,

    val error: String? = null
)

enum class ExerciseIntensity(val label: String) {
    LIGHT("Light"), MODERATE("Moderate"), VIGOROUS("Vigorous")
}

class ExerciseViewModel(
    private val addExerciseUseCase: AddExerciseUseCase,
    private val getDailyExercisesUseCase: GetDailyExercisesUseCase,
    private val getWeeklyExerciseSummaryUseCase: GetWeeklyExerciseSummaryUseCase,
    private val exerciseRepository: ExerciseRepository,
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()
    private var allExercises: List<Exercise> = emptyList()

    init {
        loadExerciseData()
        viewModelScope.launch {
            getUserProfileUseCase().collect { profile ->
                val state = _uiState.value.copy(currentWeightKg = profile.currentWeightKg)
                _uiState.value = withEstimatedCalories(state)
            }
        }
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

        viewModelScope.launch {
            exerciseRepository.getRecentExercises(30).collect { exercises ->
                _uiState.value = _uiState.value.copy(
                    recentExercises = exercises.distinctBy { it.name.trim().lowercase() }.take(5)
                )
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
            addExerciseIntensity = ExerciseIntensity.MODERATE,
            exerciseSearchQuery = "",
            selectedGuide = null,
            addExerciseSets = "",
            addExerciseReps = "",
            addExerciseError = null
        )
    }

    fun hideAddExerciseSheet() {
        _uiState.value = _uiState.value.copy(showAddSheet = false)
    }

    fun updateExerciseName(name: String) {
        _uiState.value = withEstimatedCalories(_uiState.value.copy(addExerciseName = name, addExerciseError = null))
    }

    fun applyExerciseTemplate(name: String, category: ExerciseCategory, durationMinutes: Int) {
        _uiState.value = withEstimatedCalories(_uiState.value.copy(
            addExerciseName = name,
            addExerciseCategory = category,
            addExerciseDuration = durationMinutes.toString(),
            addExerciseError = null
        ))
    }

    fun repeatExercise(exercise: Exercise) {
        _uiState.value = withEstimatedCalories(_uiState.value.copy(
            addExerciseName = exercise.name,
            addExerciseCategory = exercise.category,
            addExerciseDuration = exercise.durationMinutes.toString(),
            addExerciseSets = exercise.sets?.toString().orEmpty(),
            addExerciseReps = exercise.reps?.toString().orEmpty(),
            addExerciseError = null
        ))
    }

    fun updateExerciseCategory(category: ExerciseCategory) {
        _uiState.value = withEstimatedCalories(_uiState.value.copy(addExerciseCategory = category))
    }

    fun updateExerciseDuration(duration: String) {
        _uiState.value = withEstimatedCalories(_uiState.value.copy(addExerciseDuration = duration, addExerciseError = null))
    }

    fun updateExerciseIntensity(intensity: ExerciseIntensity) {
        _uiState.value = withEstimatedCalories(_uiState.value.copy(addExerciseIntensity = intensity))
    }

    fun updateExerciseSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(exerciseSearchQuery = query)
    }

    fun showExerciseGuide(name: String) {
        _uiState.value = _uiState.value.copy(selectedGuide = name)
    }

    fun hideExerciseGuide() {
        _uiState.value = _uiState.value.copy(selectedGuide = null)
    }

    private fun withEstimatedCalories(state: ExerciseUiState): ExerciseUiState {
        val minutes = state.addExerciseDuration.toIntOrNull()?.takeIf { it in 1..600 } ?: return state.copy(addExerciseCalories = "")
        val weightKg = state.currentWeightKg?.takeIf { it.isFinite() && it in 20.0..500.0 } ?: return state.copy(addExerciseCalories = "")
        val name = state.addExerciseName.lowercase()
        val baseMet = when {
            name.contains("run") || name.contains("jog") -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 6.0; ExerciseIntensity.MODERATE -> 8.0; ExerciseIntensity.VIGOROUS -> 11.0
            }
            name.contains("cycl") || name.contains("bike") -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 4.0; ExerciseIntensity.MODERATE -> 6.8; ExerciseIntensity.VIGOROUS -> 10.0
            }
            name.contains("walk") || name.contains("hike") -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 2.8; ExerciseIntensity.MODERATE -> 3.5; ExerciseIntensity.VIGOROUS -> 4.8
            }
            state.addExerciseCategory == ExerciseCategory.STRENGTH -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 3.0; ExerciseIntensity.MODERATE -> 5.0; ExerciseIntensity.VIGOROUS -> 6.0
            }
            state.addExerciseCategory == ExerciseCategory.FLEXIBILITY -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 2.0; ExerciseIntensity.MODERATE -> 3.0; ExerciseIntensity.VIGOROUS -> 4.0
            }
            state.addExerciseCategory == ExerciseCategory.SPORTS -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 4.0; ExerciseIntensity.MODERATE -> 7.0; ExerciseIntensity.VIGOROUS -> 10.0
            }
            else -> when (state.addExerciseIntensity) {
                ExerciseIntensity.LIGHT -> 3.0; ExerciseIntensity.MODERATE -> 5.0; ExerciseIntensity.VIGOROUS -> 7.0
            }
        }
        val calories = (baseMet * 3.5 * weightKg / 200.0 * minutes).toInt().coerceAtLeast(1)
        return state.copy(addExerciseCalories = calories.toString())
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
        if (state.addExerciseCalories.toIntOrNull() == null) {
            _uiState.value = state.copy(addExerciseError = "Add a valid weight in Profile to estimate calorie burn")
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
