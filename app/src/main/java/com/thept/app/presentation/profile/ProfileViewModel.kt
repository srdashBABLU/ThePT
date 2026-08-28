package com.thept.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thept.app.domain.model.ActivityLevel
import com.thept.app.domain.model.DeficitPace
import com.thept.app.domain.model.FitnessGoal
import com.thept.app.domain.model.Gender
import com.thept.app.domain.model.UserProfile
import com.thept.app.domain.usecase.profile.GetUserProfileUseCase
import com.thept.app.domain.usecase.profile.SaveUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val isEditing: Boolean = false,

    // Form editing state
    val editName: String = "User",
    val editAge: String = "26",
    val editGender: Gender = Gender.MALE,
    val editHeight: String = "175.0",
    val editCurrentWeight: String = "78.0",
    val editTargetWeight: String = "72.0",
    val editActivityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val editFitnessGoal: FitnessGoal = FitnessGoal.LOSE_WEIGHT,
    val editDeficitPace: DeficitPace = DeficitPace.MODERATE,
    val editCustomDeficit: String = "500",

    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    /**
     * Real-time preview of calculations based on current edit form inputs.
     */
    val previewProfile: UserProfile get() {
        val ageInt = editAge.toIntOrNull() ?: profile.age
        val heightDbl = editHeight.toDoubleOrNull() ?: profile.heightCm
        val currentWeightDbl = editCurrentWeight.toDoubleOrNull() ?: profile.currentWeightKg
        val targetWeightDbl = editTargetWeight.toDoubleOrNull() ?: profile.targetWeightKg
        val customDef = editCustomDeficit.toIntOrNull() ?: 500

        return UserProfile(
            name = editName.ifBlank { "User" },
            age = ageInt,
            gender = editGender,
            heightCm = heightDbl,
            currentWeightKg = currentWeightDbl,
            targetWeightKg = targetWeightDbl,
            activityLevel = editActivityLevel,
            fitnessGoal = editFitnessGoal,
            deficitPace = editDeficitPace,
            customDeficitCalories = customDef,
            weeklyExerciseGoalMinutes = profile.weeklyExerciseGoalMinutes,
            useMetric = profile.useMetric
        )
    }
}

class ProfileViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val saveUserProfileUseCase: SaveUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getUserProfileUseCase().collect { userProfile ->
                _uiState.value = _uiState.value.copy(
                    profile = userProfile,
                    editName = userProfile.name,
                    editAge = userProfile.age.toString(),
                    editGender = userProfile.gender,
                    editHeight = userProfile.heightCm.toString(),
                    editCurrentWeight = userProfile.currentWeightKg.toString(),
                    editTargetWeight = userProfile.targetWeightKg.toString(),
                    editActivityLevel = userProfile.activityLevel,
                    editFitnessGoal = userProfile.fitnessGoal,
                    editDeficitPace = userProfile.deficitPace,
                    editCustomDeficit = userProfile.customDeficitCalories.toString()
                )
            }
        }
    }

    fun openEditSheet() {
        val current = _uiState.value.profile
        _uiState.value = _uiState.value.copy(
            isEditing = true,
            editName = current.name,
            editAge = current.age.toString(),
            editGender = current.gender,
            editHeight = current.heightCm.toString(),
            editCurrentWeight = current.currentWeightKg.toString(),
            editTargetWeight = current.targetWeightKg.toString(),
            editActivityLevel = current.activityLevel,
            editFitnessGoal = current.fitnessGoal,
            editDeficitPace = current.deficitPace,
            editCustomDeficit = current.customDeficitCalories.toString(),
            errorMessage = null,
            successMessage = null
        )
    }

    fun closeEditSheet() {
        _uiState.value = _uiState.value.copy(isEditing = false, errorMessage = null)
    }

    fun updateName(name: String) { _uiState.value = _uiState.value.copy(editName = name) }
    fun updateAge(age: String) { _uiState.value = _uiState.value.copy(editAge = age) }
    fun updateGender(gender: Gender) { _uiState.value = _uiState.value.copy(editGender = gender) }
    fun updateHeight(height: String) { _uiState.value = _uiState.value.copy(editHeight = height) }
    fun updateCurrentWeight(weight: String) { _uiState.value = _uiState.value.copy(editCurrentWeight = weight) }
    fun updateTargetWeight(weight: String) { _uiState.value = _uiState.value.copy(editTargetWeight = weight) }
    fun updateActivityLevel(level: ActivityLevel) { _uiState.value = _uiState.value.copy(editActivityLevel = level) }
    fun updateFitnessGoal(goal: FitnessGoal) { _uiState.value = _uiState.value.copy(editFitnessGoal = goal) }
    fun updateDeficitPace(pace: DeficitPace) { _uiState.value = _uiState.value.copy(editDeficitPace = pace) }
    fun updateCustomDeficit(cal: String) { _uiState.value = _uiState.value.copy(editCustomDeficit = cal) }

    fun toggleUnits() {
        val updated = _uiState.value.profile.copy(useMetric = !_uiState.value.profile.useMetric)
        viewModelScope.launch {
            saveUserProfileUseCase(updated)
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        val age = state.editAge.toIntOrNull()
        val height = state.editHeight.toDoubleOrNull()
        val currentWeight = state.editCurrentWeight.toDoubleOrNull()
        val targetWeight = state.editTargetWeight.toDoubleOrNull()
        val customDef = state.editCustomDeficit.toIntOrNull() ?: 500

        if (age == null || age <= 0 || age > 120) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid age (1–120)")
            return
        }
        if (height == null || height < 50.0 || height > 260.0) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid height (50–260 cm)")
            return
        }
        if (currentWeight == null || currentWeight < 20.0 || currentWeight > 500.0) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid weight (20–500 kg)")
            return
        }
        if (targetWeight == null || targetWeight < 20.0 || targetWeight > 500.0) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid target weight (20–500 kg)")
            return
        }

        val updatedProfile = UserProfile(
            name = state.editName.ifBlank { "User" },
            age = age,
            gender = state.editGender,
            heightCm = height,
            currentWeightKg = currentWeight,
            targetWeightKg = targetWeight,
            activityLevel = state.editActivityLevel,
            fitnessGoal = state.editFitnessGoal,
            deficitPace = state.editDeficitPace,
            customDeficitCalories = customDef,
            weeklyExerciseGoalMinutes = state.profile.weeklyExerciseGoalMinutes,
            useMetric = state.profile.useMetric
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            val result = saveUserProfileUseCase(updatedProfile)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        isEditing = false,
                        profile = updatedProfile,
                        successMessage = "Profile and calorie targets updated!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to save profile"
                    )
                }
            )
        }
    }
}
