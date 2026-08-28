package com.thept.app.domain.usecase.profile

import com.thept.app.domain.model.UserProfile
import com.thept.app.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case to retrieve the reactive stream of the user's profile and calculated nutrition goals.
 */
class GetUserProfileUseCase(
    private val repository: UserProfileRepository
) {
    operator fun invoke(): Flow<UserProfile> {
        return repository.getUserProfile()
    }
}
