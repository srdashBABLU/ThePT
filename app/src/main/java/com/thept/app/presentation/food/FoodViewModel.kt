package com.thept.app.presentation.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.NutritionInfo
import com.thept.app.domain.usecase.food.AddFoodEntryUseCase
import com.thept.app.domain.usecase.food.GetDailyCaloriesUseCase
import com.thept.app.domain.usecase.food.GetDailyFoodEntriesUseCase
import com.thept.app.domain.usecase.food.SearchFoodUseCase
import com.thept.app.domain.usecase.profile.GetUserProfileUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * UI state for the Food Tracker screen.
 */
data class FoodUiState(
    val isLoading: Boolean = true,
    val todayEntries: List<FoodEntry> = emptyList(),
    val groupedByMeal: Map<MealType, List<FoodEntry>> = emptyMap(),
    val totalCalories: Int = 0,
    val calorieGoal: Int = 2200,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,

    // Add food sheet
    val showAddSheet: Boolean = false,
    val selectedMealType: MealType = MealType.LUNCH,
    val addFoodName: String = "",
    val addFoodCalories: String = "",
    val addFoodProtein: String = "",
    val addFoodCarbs: String = "",
    val addFoodFat: String = "",
    val addFoodServingSize: String = "",
    val addFoodError: String? = null,

    // Search
    val showSearchSheet: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<NutritionInfo> = emptyList(),
    val isSearching: Boolean = false,

    val error: String? = null
)

class FoodViewModel(
    private val addFoodEntryUseCase: AddFoodEntryUseCase,
    private val getDailyFoodEntriesUseCase: GetDailyFoodEntriesUseCase,
    private val getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
    private val searchFoodUseCase: SearchFoodUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodUiState())
    val uiState: StateFlow<FoodUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadFoodData()
    }

    fun loadFoodData() {
        // Load profile and dynamic calorie target
        viewModelScope.launch {
            getUserProfileUseCase().collect { profile ->
                _uiState.value = _uiState.value.copy(
                    calorieGoal = profile.targetDailyCalories
                )
            }
        }

        viewModelScope.launch {
            getDailyFoodEntriesUseCase().collect { entries ->
                val grouped = entries.groupBy { it.mealType }
                _uiState.value = _uiState.value.copy(
                    todayEntries = entries,
                    groupedByMeal = grouped,
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            getDailyCaloriesUseCase().collect { total ->
                _uiState.value = _uiState.value.copy(totalCalories = total)
            }
        }

        viewModelScope.launch {
            getDailyCaloriesUseCase.macros().collect { (protein, carbs, fat) ->
                _uiState.value = _uiState.value.copy(
                    totalProtein = protein,
                    totalCarbs = carbs,
                    totalFat = fat
                )
            }
        }
    }

    fun showAddFoodSheet(mealType: MealType = MealType.LUNCH) {
        _uiState.value = _uiState.value.copy(
            showAddSheet = true,
            selectedMealType = mealType,
            addFoodName = "",
            addFoodCalories = "",
            addFoodProtein = "",
            addFoodCarbs = "",
            addFoodFat = "",
            addFoodServingSize = "",
            addFoodError = null
        )
    }

    fun hideAddFoodSheet() {
        _uiState.value = _uiState.value.copy(showAddSheet = false)
    }

    fun updateFoodName(name: String) {
        _uiState.value = _uiState.value.copy(addFoodName = name, addFoodError = null)
    }

    fun updateFoodCalories(calories: String) {
        _uiState.value = _uiState.value.copy(addFoodCalories = calories, addFoodError = null)
    }

    fun updateFoodProtein(protein: String) {
        _uiState.value = _uiState.value.copy(addFoodProtein = protein)
    }

    fun updateFoodCarbs(carbs: String) {
        _uiState.value = _uiState.value.copy(addFoodCarbs = carbs)
    }

    fun updateFoodFat(fat: String) {
        _uiState.value = _uiState.value.copy(addFoodFat = fat)
    }

    fun updateFoodServingSize(size: String) {
        _uiState.value = _uiState.value.copy(addFoodServingSize = size)
    }

    fun selectMealType(mealType: MealType) {
        _uiState.value = _uiState.value.copy(selectedMealType = mealType)
    }

    fun saveFoodEntry() {
        val state = _uiState.value
        val calories = state.addFoodCalories.toIntOrNull()

        if (state.addFoodName.isBlank()) {
            _uiState.value = state.copy(addFoodError = "Please enter a food name")
            return
        }
        if (calories == null || calories < 0) {
            _uiState.value = state.copy(addFoodError = "Please enter valid calories")
            return
        }

        viewModelScope.launch {
            val entry = FoodEntry(
                name = state.addFoodName.trim(),
                calories = calories,
                proteinGrams = state.addFoodProtein.toDoubleOrNull() ?: 0.0,
                carbsGrams = state.addFoodCarbs.toDoubleOrNull() ?: 0.0,
                fatGrams = state.addFoodFat.toDoubleOrNull() ?: 0.0,
                servingSize = state.addFoodServingSize.trim(),
                mealType = state.selectedMealType,
                date = LocalDate.now()
            )

            val result = addFoodEntryUseCase(entry)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showAddSheet = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        addFoodError = error.message ?: "Failed to save"
                    )
                }
            )
        }
    }

    // ─── Search ─────────────────────────────────────────────────────────

    fun showSearchSheet() {
        _uiState.value = _uiState.value.copy(
            showSearchSheet = true,
            searchQuery = "",
            searchResults = emptyList()
        )
    }

    fun hideSearchSheet() {
        _uiState.value = _uiState.value.copy(showSearchSheet = false)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)

        // Debounced search
        searchJob?.cancel()
        if (query.length >= 2) {
            searchJob = viewModelScope.launch {
                delay(300) // Debounce
                _uiState.value = _uiState.value.copy(isSearching = true)
                val result = searchFoodUseCase(query)
                result.fold(
                    onSuccess = { results ->
                        _uiState.value = _uiState.value.copy(
                            searchResults = results,
                            isSearching = false
                        )
                    },
                    onFailure = {
                        _uiState.value = _uiState.value.copy(isSearching = false)
                    }
                )
            }
        } else {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
        }
    }

    fun selectSearchResult(nutritionInfo: NutritionInfo) {
        _uiState.value = _uiState.value.copy(
            showSearchSheet = false,
            showAddSheet = true,
            addFoodName = nutritionInfo.foodName,
            addFoodCalories = nutritionInfo.calories.toString(),
            addFoodProtein = nutritionInfo.proteinGrams.toString(),
            addFoodCarbs = nutritionInfo.carbsGrams.toString(),
            addFoodFat = nutritionInfo.fatGrams.toString(),
            addFoodServingSize = nutritionInfo.servingSize
        )
    }
}
