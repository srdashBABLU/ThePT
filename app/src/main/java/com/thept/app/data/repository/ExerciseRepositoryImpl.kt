package com.thept.app.data.repository

import com.thept.app.data.local.dao.ExerciseDao
import com.thept.app.data.mapper.ExerciseMapper.toDomain
import com.thept.app.data.mapper.ExerciseMapper.toDomainList
import com.thept.app.data.mapper.ExerciseMapper.toEntity
import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class ExerciseRepositoryImpl(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    override fun getExercisesByDate(date: LocalDate): Flow<List<Exercise>> {
        return exerciseDao.getExercisesByDate(date.toString()).map { it.toDomainList() }
    }

    override fun getRecentExercises(limit: Int): Flow<List<Exercise>> {
        return exerciseDao.getRecentExercises(limit.coerceIn(1, 100)).map { it.toDomainList() }
    }

    override fun getExercisesByCategory(
        date: LocalDate,
        category: ExerciseCategory
    ): Flow<List<Exercise>> {
        return exerciseDao.getExercisesByDateAndCategory(date.toString(), category.name)
            .map { it.toDomainList() }
    }

    override fun getDailyExerciseMinutes(date: LocalDate): Flow<Int> {
        return exerciseDao.getDailyExerciseMinutes(date.toString())
    }

    override fun getDailyCaloriesBurned(date: LocalDate): Flow<Int> {
        return exerciseDao.getDailyCaloriesBurned(date.toString())
    }

    override fun getExercisesBetweenDates(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Exercise>> {
        return exerciseDao.getExercisesBetweenDates(
            startDate.toString(),
            endDate.toString()
        ).map { it.toDomainList() }
    }

    override suspend fun addExercise(exercise: Exercise) {
        exerciseDao.insert(exercise.toEntity())
    }

    override suspend fun updateExercise(exercise: Exercise) {
        exerciseDao.update(exercise.toEntity())
    }

    override suspend fun deleteExercise(id: Long) {
        exerciseDao.deleteById(id)
    }
}
