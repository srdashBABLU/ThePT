package com.thept.app.data.mapper

import com.thept.app.data.local.entity.WeightEntity
import com.thept.app.domain.model.Weight
import java.time.LocalDate

/**
 * Mapper functions to convert between WeightEntity (data layer) and Weight (domain layer).
 */
object WeightMapper {

    fun WeightEntity.toDomain(): Weight {
        return Weight(
            id = id,
            weightKg = weightKg,
            date = LocalDate.parse(date),
            note = note
        )
    }

    fun Weight.toEntity(): WeightEntity {
        return WeightEntity(
            id = id,
            weightKg = weightKg,
            date = date.toString(),
            note = note
        )
    }

    fun List<WeightEntity>.toDomainList(): List<Weight> {
        return map { it.toDomain() }
    }
}
