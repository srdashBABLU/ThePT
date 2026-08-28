package com.thept.app.data.mapper

import com.thept.app.data.local.entity.UserProfileEntity
import com.thept.app.domain.model.ActivityLevel
import com.thept.app.domain.model.DeficitPace
import com.thept.app.domain.model.FitnessGoal
import com.thept.app.domain.model.Gender
import com.thept.app.domain.model.UserProfile

object UserProfileMapper {

    fun UserProfileEntity.toDomain(): UserProfile {
        return UserProfile(
            name = name,
            age = age,
            gender = runCatching { Gender.valueOf(gender) }.getOrDefault(Gender.MALE),
            heightCm = heightCm,
            currentWeightKg = currentWeightKg,
            targetWeightKg = targetWeightKg,
            activityLevel = runCatching { ActivityLevel.valueOf(activityLevel) }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE),
            fitnessGoal = runCatching { FitnessGoal.valueOf(fitnessGoal) }.getOrDefault(FitnessGoal.LOSE_WEIGHT),
            deficitPace = runCatching { DeficitPace.valueOf(deficitPace) }.getOrDefault(DeficitPace.MODERATE),
            customDeficitCalories = customDeficitCalories,
            weeklyExerciseGoalMinutes = weeklyExerciseGoalMinutes,
            useMetric = useMetric
        )
    }

    fun UserProfile.toEntity(): UserProfileEntity {
        return UserProfileEntity(
            id = 1,
            name = name,
            age = age,
            gender = gender.name,
            heightCm = heightCm,
            currentWeightKg = currentWeightKg,
            targetWeightKg = targetWeightKg,
            activityLevel = activityLevel.name,
            fitnessGoal = fitnessGoal.name,
            deficitPace = deficitPace.name,
            customDeficitCalories = customDeficitCalories,
            weeklyExerciseGoalMinutes = weeklyExerciseGoalMinutes,
            useMetric = useMetric
        )
    }
}
