package com.thept.app.presentation.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.NutritionInfo
import com.thept.app.domain.repository.FoodRepository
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
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import java.time.LocalDate

/**
 * UI state for the Food Tracker screen.
 */
data class FoodUiState(
    val isLoading: Boolean = true,
    val todayEntries: List<FoodEntry> = emptyList(),
    val groupedByMeal: Map<MealType, List<FoodEntry>> = emptyMap(),
    val recentFoodEntries: List<FoodEntry> = emptyList(),
    val recentSupplements: List<FoodEntry> = emptyList(),
    val totalCalories: Int = 0,
    val calorieGoal: Int = 2200,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val weeklyCalories: Map<LocalDate, Int> = emptyMap(),

    // Add food sheet
    val showAddSheet: Boolean = false,
    val selectedMealType: MealType = MealType.LUNCH,
    val addFoodName: String = "",
    val addFoodCalories: String = "",
    val addFoodProtein: String = "",
    val addFoodCarbs: String = "",
    val addFoodFat: String = "",
    val addFoodServingSize: String = "",
    val addFoodPhotoUrl: String? = null,
    val addFoodError: String? = null,
    val isSaving: Boolean = false,

    // Search
    val showSearchSheet: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<NutritionInfo> = emptyList(),
    val isSearching: Boolean = false,
    val searchMealType: MealType = MealType.LUNCH,
    val isQuickAdding: Boolean = false,
    val quickAddMessage: String? = null,

    val error: String? = null
)

class FoodViewModel(
    private val addFoodEntryUseCase: AddFoodEntryUseCase,
    private val getDailyFoodEntriesUseCase: GetDailyFoodEntriesUseCase,
    private val getDailyCaloriesUseCase: GetDailyCaloriesUseCase,
    private val searchFoodUseCase: SearchFoodUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val foodRepository: FoodRepository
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
                    totalCalories = entries.sumOf { it.calories },
                    totalProtein = entries.sumOf { it.proteinGrams },
                    totalCarbs = entries.sumOf { it.carbsGrams },
                    totalFat = entries.sumOf { it.fatGrams },
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            foodRepository.getRecentFoodEntries(30).collect { entries ->
                val uniqueEntries = entries.distinctBy { it.name.trim().lowercase() }
                _uiState.value = _uiState.value.copy(
                    recentFoodEntries = uniqueEntries.filter { it.mealType != MealType.SUPPLEMENT }.take(5),
                    recentSupplements = uniqueEntries.filter { it.mealType == MealType.SUPPLEMENT }.take(3)
                )
            }
        }

        viewModelScope.launch {
            getDailyCaloriesUseCase.history(7).collect { history ->
                _uiState.value = _uiState.value.copy(weeklyCalories = history.toMap())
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
            addFoodPhotoUrl = null,
            addFoodError = null,
            isSaving = false
        )
    }

    fun hideAddFoodSheet() {
        _uiState.value = _uiState.value.copy(showAddSheet = false)
    }

    fun deleteFoodEntry(id: Long) {
        viewModelScope.launch {
            runCatching { foodRepository.deleteFoodEntry(id) }
                .onFailure { error -> _uiState.value = _uiState.value.copy(error = error.message ?: "Could not delete this entry") }
        }
    }

    fun updateFoodName(name: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            addFoodName = name,
            addFoodPhotoUrl = if (name.trim().equals(state.addFoodName.trim(), ignoreCase = true)) state.addFoodPhotoUrl else null,
            addFoodError = null
        )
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
        _uiState.value = if (mealType == MealType.SUPPLEMENT) {
            _uiState.value.copy(selectedMealType = mealType, addFoodCalories = "", addFoodProtein = "", addFoodCarbs = "", addFoodFat = "")
        } else {
            _uiState.value.copy(selectedMealType = mealType)
        }
    }

    fun selectSearchMealType(mealType: MealType) {
        if (mealType != MealType.SUPPLEMENT) {
            _uiState.value = _uiState.value.copy(searchMealType = mealType, quickAddMessage = null)
        }
    }

    fun quickAddRecentFood(entry: FoodEntry) = quickAddFood(
        name = entry.name,
        calories = entry.calories,
        protein = entry.proteinGrams,
        carbs = entry.carbsGrams,
        fat = entry.fatGrams,
        servingSize = entry.servingSize,
        photoUrl = entry.photoUrl,
        mealType = _uiState.value.searchMealType
    )

    fun quickAddRecentSupplement(entry: FoodEntry) = quickAddFood(
        name = entry.name,
        calories = entry.calories,
        protein = entry.proteinGrams,
        carbs = entry.carbsGrams,
        fat = entry.fatGrams,
        servingSize = entry.servingSize,
        photoUrl = entry.photoUrl,
        mealType = MealType.SUPPLEMENT
    )

    fun quickAddSearchResult(info: NutritionInfo) = quickAddFood(
        name = info.foodName,
        calories = info.calories,
        protein = info.proteinGrams,
        carbs = info.carbsGrams,
        fat = info.fatGrams,
        servingSize = info.servingSize,
        photoUrl = info.photoUrl,
        mealType = _uiState.value.searchMealType
    )

    private fun quickAddFood(name: String, calories: Int, protein: Double, carbs: Double, fat: Double, servingSize: String, photoUrl: String?, mealType: MealType) {
        if (_uiState.value.isQuickAdding) return
        val state = _uiState.value
        _uiState.value = state.copy(isQuickAdding = true, quickAddMessage = null)
        viewModelScope.launch {
            val entry = FoodEntry(
                name = name,
                calories = calories,
                proteinGrams = protein,
                carbsGrams = carbs,
                fatGrams = fat,
                servingSize = servingSize,
                photoUrl = photoUrl,
                mealType = mealType,
                date = LocalDate.now()
            )
            addFoodEntryUseCase(entry).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isQuickAdding = false,
                        quickAddMessage = "Added $name to ${mealType.name.lowercase()}"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isQuickAdding = false,
                        quickAddMessage = error.message ?: "Could not add this food"
                    )
                }
            )
        }
    }

    fun saveFoodEntry() {
        val state = _uiState.value
        if (state.isSaving) return
        val supplement = state.selectedMealType == MealType.SUPPLEMENT
        val calories = if (supplement) 0 else state.addFoodCalories.toIntOrNull()

        if (state.addFoodName.isBlank()) {
            _uiState.value = state.copy(addFoodError = "Please enter a food name")
            return
        }
        if (!supplement && (calories == null || calories < 0)) {
            _uiState.value = state.copy(addFoodError = "Please enter valid calories")
            return
        }

        fun parseMacro(value: String): Double? = if (value.isBlank()) 0.0 else value.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
        val protein = if (supplement) 0.0 else parseMacro(state.addFoodProtein)
        val carbs = if (supplement) 0.0 else parseMacro(state.addFoodCarbs)
        val fat = if (supplement) 0.0 else parseMacro(state.addFoodFat)
        if (protein == null || carbs == null || fat == null) {
            _uiState.value = state.copy(addFoodError = "Enter non-negative macro values, or leave them blank")
            return
        }

        _uiState.value = state.copy(isSaving = true)
        viewModelScope.launch {
            val entry = FoodEntry(
                name = state.addFoodName.trim(),
                calories = calories ?: 0,
                proteinGrams = protein,
                carbsGrams = carbs,
                fatGrams = fat,
                servingSize = state.addFoodServingSize.trim(),
                photoUrl = state.addFoodPhotoUrl,
                mealType = state.selectedMealType,
                date = LocalDate.now()
            )

            val result = addFoodEntryUseCase(entry)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showAddSheet = false, isSaving = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        addFoodError = error.message ?: "Failed to save",
                        isSaving = false
                    )
                }
            )
        }
    }

    // ─── Search ─────────────────────────────────────────────────────────

    fun showSearchSheet() {
        searchJob?.cancel()
        _uiState.value = _uiState.value.copy(
            showSearchSheet = true,
            searchQuery = "",
            searchResults = emptyList(),
            isSearching = false
        )
    }

    fun hideSearchSheet() {
        searchJob?.cancel()
        _uiState.value = _uiState.value.copy(showSearchSheet = false, isSearching = false)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            searchResults = emptyList(),
            isSearching = query.length >= 2
        )

        // Debounced search
        searchJob?.cancel()
        if (query.length >= 2) {
            searchJob = viewModelScope.launch {
                delay(300) // Debounce
                val result = searchFoodUseCase(query)
                coroutineContext.ensureActive()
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
            _uiState.value = _uiState.value.copy(searchResults = emptyList(), isSearching = false)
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
            addFoodServingSize = nutritionInfo.servingSize,
            addFoodPhotoUrl = nutritionInfo.photoUrl,
            selectedMealType = _uiState.value.searchMealType
        )
    }

    fun updateFoodPhotoUrl(photoUrl: String?) {
        _uiState.value = _uiState.value.copy(addFoodPhotoUrl = photoUrl)
    }
}
