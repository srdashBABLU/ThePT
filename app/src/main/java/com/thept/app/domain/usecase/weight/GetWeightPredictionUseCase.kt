package com.thept.app.domain.usecase.weight

import com.thept.app.core.util.PredictionEngine
import com.thept.app.domain.model.Weight
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.domain.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Use case for generating weight predictions using linear regression.
 * Consumes weight history and runs the prediction engine.
 */
class GetWeightPredictionUseCase(
    private val repository: WeightRepository
) {
    operator fun invoke(
        historyDays: Int = 30,
        predictDays: Int = 7
    ): Flow<WeightPrediction?> {
        return repository.getWeightHistory(historyDays).map { history ->
            if (history.size < 3) null
            else PredictionEngine.predictWeight(history, predictDays)
        }
    }
}
