package com.thept.app.data.repository

import com.thept.app.data.local.dao.WeightDao
import com.thept.app.data.mapper.WeightMapper.toDomain
import com.thept.app.data.mapper.WeightMapper.toDomainList
import com.thept.app.data.mapper.WeightMapper.toEntity
import com.thept.app.domain.model.Weight
import com.thept.app.domain.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class WeightRepositoryImpl(
    private val weightDao: WeightDao
) : WeightRepository {

    override fun getWeightHistory(days: Int): Flow<List<Weight>> {
        val startDate = LocalDate.now().minusDays((days.coerceAtLeast(1) - 1).toLong()).toString()
        return weightDao.getWeightsSince(startDate).map { entities ->
            entities.toDomainList()
        }
    }

    override fun getLatestWeight(): Flow<Weight?> {
        return weightDao.getLatestWeight().map { it?.toDomain() }
    }

    override fun getAllWeights(): Flow<List<Weight>> {
        return weightDao.getAllWeights().map { entities ->
            entities.toDomainList()
        }
    }

    override suspend fun addWeight(weight: Weight) {
        weightDao.insert(weight.toEntity())
    }

    override suspend fun updateWeight(weight: Weight) {
        weightDao.update(weight.toEntity())
    }

    override suspend fun deleteWeight(id: Long) {
        weightDao.deleteById(id)
    }
}
