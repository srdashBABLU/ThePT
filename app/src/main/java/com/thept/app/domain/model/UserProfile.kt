package com.thept.app.domain.model

enum class Gender {
    MALE,
    FEMALE
}

enum class ActivityLevel(val multiplier: Double, val label: String, val description: String) {
    SEDENTARY(1.2, "Sedentary", "Little/no exercise, desk job"),
    LIGHTLY_ACTIVE(1.375, "Lightly Active", "Exercise 1–3 times/week"),
    MODERATELY_ACTIVE(1.55, "Moderately Active", "Exercise 3–5 times/week"),
    VERY_ACTIVE(1.725, "Very Active", "Intense exercise 6–7 times/week"),
    EXTRA_ACTIVE(1.9, "Extremely Active", "Heavy physical job / 2x daily training")
}

enum class FitnessGoal(val label: String) {
    LOSE_WEIGHT("Lose Weight / Fat Loss"),
    MAINTAIN_WEIGHT("Maintain Weight"),
    GAIN_MUSCLE("Build Muscle / Lean Bulk")
}

enum class DeficitPace(val calorieDeficit: Int, val weeklyChangeKg: Double, val label: String) {
    MILD(250, 0.25, "Mild (-250 kcal/day, ~0.25 kg/wk)"),
    MODERATE(500, 0.50, "Recommended (-500 kcal/day, ~0.50 kg/wk)"),
    AGGRESSIVE(750, 0.75, "Aggressive (-750 kcal/day, ~0.75 kg/wk)"),
    CUSTOM(0, 0.0, "Custom Deficit")
}

/**
 * Domain model representing user physical details and goals with scientific formulas
 * (Mifflin-St Jeor BMR, TDEE, Calorie Deficit suggestions, and Macro targets).
 */
data class UserProfile(
    val name: String = "User",
    val age: Int = 26,
    val gender: Gender = Gender.MALE,
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 78.0,
    val targetWeightKg: Double = 72.0,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val fitnessGoal: FitnessGoal = FitnessGoal.LOSE_WEIGHT,
    val deficitPace: DeficitPace = DeficitPace.MODERATE,
    val customDeficitCalories: Int = 500,
    val weeklyExerciseGoalMinutes: Int = 150,
    val useMetric: Boolean = true
) {
    // ─── Scientific Calculations ───────────────────────────────────────────

    /**
     * Basal Metabolic Rate (BMR) using Mifflin-St Jeor equation.
     */
    val bmr: Int get() {
        val base = (10.0 * currentWeightKg) + (6.25 * heightCm) - (5.0 * age)
        return when (gender) {
            Gender.MALE -> (base + 5).toInt()
            Gender.FEMALE -> (base - 161).toInt()
        }
    }

    /**
     * Total Daily Energy Expenditure (TDEE / Maintenance calories).
     */
    val tdee: Int get() = (bmr * activityLevel.multiplier).toInt()

    /**
     * Effective calorie deficit or surplus.
     */
    val effectiveDeficit: Int get() = when (fitnessGoal) {
        FitnessGoal.LOSE_WEIGHT -> if (deficitPace == DeficitPace.CUSTOM) customDeficitCalories else deficitPace.calorieDeficit
        FitnessGoal.MAINTAIN_WEIGHT -> 0
        FitnessGoal.GAIN_MUSCLE -> -300 // 300 kcal surplus
    }

    /**
     * Scientifically calculated target daily calories based on height, weight, activity, and deficit.
     * Guaranteed minimum of 1200 kcal for nutritional safety.
     */
    val targetDailyCalories: Int get() {
        val calculated = tdee - effectiveDeficit
        return calculated.coerceAtLeast(1200)
    }

    /**
     * BMI = weight / (height in meters)^2
     */
    val bmi: Double get() {
        val heightM = heightCm / 100.0
        return if (heightM > 0) currentWeightKg / (heightM * heightM) else 0.0
    }

    val bmiCategory: String get() = when {
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Normal Weight"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }

    /**
     * Macro distribution tailored for body composition:
     * - Protein: 2.0g per kg body weight (high protein preservation)
     * - Fat: 25% of daily calories
     * - Carbs: Remaining calories
     */
    val targetProteinGrams: Double get() = (currentWeightKg * 2.0).coerceAtLeast(60.0)
    val targetFatGrams: Double get() = ((targetDailyCalories * 0.25) / 9.0).coerceAtLeast(30.0)
    val targetCarbsGrams: Double get() {
        val proteinCals = targetProteinGrams * 4.0
        val fatCals = targetFatGrams * 9.0
        val remainingCals = (targetDailyCalories - proteinCals - fatCals).coerceAtLeast(0.0)
        return remainingCals / 4.0
    }

    /**
     * Estimated time (in weeks) to reach target weight based on deficit pace.
     * (~7700 kcal ≈ 1 kg of body fat)
     */
    val estimatedWeeksToGoal: Double? get() {
        val weightDiff = currentWeightKg - targetWeightKg
        if (fitnessGoal == FitnessGoal.LOSE_WEIGHT && weightDiff > 0 && effectiveDeficit > 0) {
            val totalCalorieDeficitNeeded = weightDiff * 7700.0
            val weeklyDeficit = effectiveDeficit * 7.0
            return totalCalorieDeficitNeeded / weeklyDeficit
        } else if (fitnessGoal == FitnessGoal.GAIN_MUSCLE && weightDiff < 0) {
            val weightToGain = -weightDiff
            val weeklySurplus = 300 * 7.0
            return (weightToGain * 7700.0) / weeklySurplus
        }
        return null
    }
}
