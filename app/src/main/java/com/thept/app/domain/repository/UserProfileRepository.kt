package com.thept.app.domain.repository

import com.thept.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing user personal profile and nutrition parameters.
 */
interface UserProfileRepository {
    fun getUserProfile(): Flow<UserProfile>
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun updateWeight(weightKg: Double)
    suspend fun updateHeight(heightCm: Double)
}
