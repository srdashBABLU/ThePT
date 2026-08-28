package com.thept.app.domain.repository

import com.thept.app.domain.model.Weight
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for weight data operations.
 * Implemented in the data layer — domain layer has no knowledge of the implementation.
 */
interface WeightRepository {
    fun getWeightHistory(days: Int): Flow<List<Weight>>
    fun getLatestWeight(): Flow<Weight?>
    fun getAllWeights(): Flow<List<Weight>>
    suspend fun addWeight(weight: Weight)
    suspend fun updateWeight(weight: Weight)
    suspend fun deleteWeight(id: Long)
}
