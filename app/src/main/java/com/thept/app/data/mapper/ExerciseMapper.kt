package com.thept.app.data.mapper

import com.thept.app.data.local.entity.ExerciseEntity
import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import java.time.LocalDate

/**
 * Mapper functions for exercise entities and domain models.
 */
object ExerciseMapper {

    fun ExerciseEntity.toDomain(): Exercise {
        return Exercise(
            id = id,
            name = name,
            category = ExerciseCategory.valueOf(category),
            durationMinutes = durationMinutes,
            caloriesBurned = caloriesBurned,
            sets = sets,
            reps = reps,
            date = LocalDate.parse(date)
        )
    }

    fun Exercise.toEntity(): ExerciseEntity {
        return ExerciseEntity(
            id = id,
            name = name,
            category = category.name,
            durationMinutes = durationMinutes,
            caloriesBurned = caloriesBurned,
            sets = sets,
            reps = reps,
            date = date.toString()
        )
    }

    fun List<ExerciseEntity>.toDomainList(): List<Exercise> {
        return map { it.toDomain() }
    }
}
