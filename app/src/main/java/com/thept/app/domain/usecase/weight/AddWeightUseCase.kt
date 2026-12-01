package com.thept.app.domain.usecase.weight

import com.thept.app.domain.model.Weight
import com.thept.app.domain.repository.WeightRepository

/**
 * Use case for adding a new weight entry.
 * Validates the weight value before saving.
 */
class AddWeightUseCase(
    private val repository: WeightRepository
) {
    suspend operator fun invoke(weight: Weight): Result<Unit> {
        return try {
            // Validate weight range (20-500 kg is reasonable for human weight)
            if (!weight.weightKg.isFinite() || weight.weightKg !in 20.0..500.0) {
                return Result.failure(
                    IllegalArgumentException("Weight must be between 20 and 500 kg")
                )
            }
            repository.addWeight(weight)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
