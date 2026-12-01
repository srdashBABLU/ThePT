package com.thept.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.core.util.DateUtils
import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.Weight
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.domain.usecase.exercise.GetDailyExercisesUseCase
import com.thept.app.domain.usecase.exercise.GetWeeklyExerciseSummaryUseCase
import com.thept.app.domain.usecase.exercise.WeeklyExerciseSummary
import com.thept.app.domain.usecase.food.GetDailyCaloriesUseCase
import com.thept.app.domain.usecase.food.GetDailyFoodEntriesUseCase
import com.thept.app.domain.usecase.profile.GetUserProfileUseCase
import com.thept.app.domain.usecase.weight.GetWeightHistoryUseCase
import com.thept.app.domain.usecase.weight.GetWeightPredictionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.time.LocalDate

/**
 * UI state for the Dashboard screen.
 */
data class DashboardUiState(
    val isLoading: Boolean = true,
    val greeting: String = DateUtils.getGreeting(),
    val todayFormatted: String = DateUtils.formatFullDate(LocalDate.now()),

    // KPI data
    val todayCalories: Int = 0,
    val calorieGoal: Int = 2200,
    val currentWeight: Double? = null,
    val previousWeight: Double? = null,
    val todayExerciseMinutes: Int = 0,
    val yesterdayExerciseMinutes: Int = 0,

    // Macros
    val todayProtein: Double = 0.0,
    val todayCarbs: Double = 0.0,
    val todayFat: Double = 0.0,

    // Meals breakdown
    val mealCalories: Map<MealType, Int> = emptyMap(),
    val todayFoodEntries: List<FoodEntry> = emptyList(),

    // Exercises
    val todayExercises: List<Exercise> = emptyList(),
    val todayCaloriesBurned: Int = 0,

    // Weight data
    val weightHistory: List<Weight> = emptyList(),
    val weightPrediction: WeightPrediction? = null,

    // Weekly summary
    val weeklySummary: WeeklyExerciseSummary? = null,
    val weeklyAvgCalories: Int = 0,
    val weeklyWeightChange: Double? = null,

    val error: String? = null
)

class DashboardViewModel(
    private val getWeightHistory: GetWeightHistoryUseCase,
    private val getWeightPrediction: GetWeightPredictionUseCase,
    private val getDailyCalories: GetDailyCaloriesUseCase,
    private val getDailyFoodEntries: GetDailyFoodEntriesUseCase,
    private val getDailyExercises: GetDailyExercisesUseCase,
    private val getUserProfile: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    private val dashboardJobs = mutableListOf<Job>()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        dashboardJobs.forEach { it.cancel() }
        dashboardJobs.clear()
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        // Load profile & dynamic target calories
        dashboardJobs += viewModelScope.launch {
            getUserProfile().collect { profile ->
                _uiState.value = _uiState.value.copy(
                    calorieGoal = profile.targetDailyCalories
                )
            }
        }

        // Derive daily totals from one observed entries flow to avoid duplicate Room reads.
        dashboardJobs += viewModelScope.launch {
            getDailyFoodEntries().collect { entries ->
                val mealCals = entries.groupBy { it.mealType }
                    .mapValues { (_, foods) -> foods.sumOf { it.calories } }
                val protein = entries.sumOf { it.proteinGrams }
                val carbs = entries.sumOf { it.carbsGrams }
                val fat = entries.sumOf { it.fatGrams }
                _uiState.value = _uiState.value.copy(
                    todayFoodEntries = entries,
                    mealCalories = mealCals,
                    todayCalories = entries.sumOf { it.calories },
                    todayProtein = protein,
                    todayCarbs = carbs,
                    todayFat = fat
                )
            }
        }

        // Load today's exercises
        dashboardJobs += viewModelScope.launch {
            getDailyExercises().collect { exercises ->
                val totalMinutes = exercises.sumOf { it.durationMinutes }
                val totalBurned = exercises.sumOf { it.caloriesBurned }
                _uiState.value = _uiState.value.copy(
                    todayExercises = exercises,
                    todayExerciseMinutes = totalMinutes,
                    todayCaloriesBurned = totalBurned
                )
            }
        }

        // Load weight data (30 days history)
        dashboardJobs += viewModelScope.launch {
            getWeightHistory(30).collect { weights ->
                val current = weights.lastOrNull()?.weightKg
                val previous = if (weights.size >= 2) weights[weights.size - 2].weightKg else null

                // Calculate weekly weight change
                val weekAgoWeight = weights.filter { 
                    it.date <= LocalDate.now().minusDays(6) 
                }.lastOrNull()?.weightKg
                val weeklyChange = if (current != null && weekAgoWeight != null) {
                    current - weekAgoWeight
                } else null

                _uiState.value = _uiState.value.copy(
                    weightHistory = weights,
                    currentWeight = current,
                    previousWeight = previous,
                    weeklyWeightChange = weeklyChange,
                    isLoading = false
                )
            }
        }

        // Load weight prediction
        dashboardJobs += viewModelScope.launch {
            getWeightPrediction(30, 7).collect { prediction ->
                _uiState.value = _uiState.value.copy(weightPrediction = prediction)
            }
        }

        // Load calorie history for weekly average
        dashboardJobs += viewModelScope.launch {
            getDailyCalories.history(7).collect { history ->
                val avg = if (history.isNotEmpty()) {
                    history.sumOf { it.second } / 7
                } else 0
                _uiState.value = _uiState.value.copy(weeklyAvgCalories = avg)
            }
        }
    }

    fun refresh() {
        loadDashboardData()
    }
}
