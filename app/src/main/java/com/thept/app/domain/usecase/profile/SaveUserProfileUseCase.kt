package com.thept.app.domain.usecase.profile

import com.thept.app.domain.model.UserProfile
import com.thept.app.domain.repository.UserProfileRepository

/**
 * Use case to save and update user personal profile with validation.
 */
class SaveUserProfileUseCase(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(profile: UserProfile): Result<Unit> {
        return try {
            if (profile.age <= 0 || profile.age > 120) {
                return Result.failure(IllegalArgumentException("Please enter a valid age (1–120)"))
            }
            if (profile.heightCm < 50.0 || profile.heightCm > 260.0) {
                return Result.failure(IllegalArgumentException("Height must be between 50 and 260 cm"))
            }
            if (profile.currentWeightKg < 20.0 || profile.currentWeightKg > 500.0) {
                return Result.failure(IllegalArgumentException("Weight must be between 20 and 500 kg"))
            }
            if (profile.targetWeightKg < 20.0 || profile.targetWeightKg > 500.0) {
                return Result.failure(IllegalArgumentException("Target weight must be between 20 and 500 kg"))
            }

            repository.saveUserProfile(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
