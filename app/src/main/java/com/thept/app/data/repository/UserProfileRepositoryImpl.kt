package com.thept.app.data.repository

import com.thept.app.data.local.dao.UserProfileDao
import com.thept.app.data.mapper.UserProfileMapper.toDomain
import com.thept.app.data.mapper.UserProfileMapper.toEntity
import com.thept.app.domain.model.UserProfile
import com.thept.app.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserProfileRepositoryImpl(
    private val userProfileDao: UserProfileDao
) : UserProfileRepository {

    override fun getUserProfile(): Flow<UserProfile> {
        return userProfileDao.getUserProfile().map { entity ->
            entity?.toDomain() ?: UserProfile() // Return default profile if not yet created
        }
    }

    override suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdate(profile.toEntity())
    }

    override suspend fun updateWeight(weightKg: Double) {
        userProfileDao.updateWeight(weightKg)
    }

    override suspend fun updateHeight(heightCm: Double) {
        userProfileDao.updateHeight(heightCm)
    }
}
