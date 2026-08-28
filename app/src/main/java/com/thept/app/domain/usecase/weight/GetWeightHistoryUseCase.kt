package com.thept.app.domain.usecase.weight

import com.thept.app.domain.model.Weight
import com.thept.app.domain.repository.WeightRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for retrieving weight history.
 */
class GetWeightHistoryUseCase(
    private val repository: WeightRepository
) {
    operator fun invoke(days: Int = 30): Flow<List<Weight>> {
        return repository.getWeightHistory(days)
    }

    fun getLatest(): Flow<Weight?> {
        return repository.getLatestWeight()
    }
}
