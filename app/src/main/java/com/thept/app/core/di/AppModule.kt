package com.thept.app.core.di

import com.thept.app.data.repository.ExerciseRepositoryImpl
import com.thept.app.data.repository.FoodRepositoryImpl
import com.thept.app.data.repository.UserProfileRepositoryImpl
import com.thept.app.data.repository.WeightRepositoryImpl
import com.thept.app.domain.repository.ExerciseRepository
import com.thept.app.domain.repository.FoodRepository
import com.thept.app.domain.repository.UserProfileRepository
import com.thept.app.domain.repository.WeightRepository
import com.thept.app.domain.usecase.exercise.AddExerciseUseCase
import com.thept.app.domain.usecase.exercise.GetDailyExercisesUseCase
import com.thept.app.domain.usecase.exercise.GetWeeklyExerciseSummaryUseCase
import com.thept.app.domain.usecase.food.AddFoodEntryUseCase
import com.thept.app.domain.usecase.food.GetDailyCaloriesUseCase
import com.thept.app.domain.usecase.food.GetDailyFoodEntriesUseCase
import com.thept.app.domain.usecase.food.SearchFoodUseCase
import com.thept.app.domain.usecase.profile.GetUserProfileUseCase
import com.thept.app.domain.usecase.profile.SaveUserProfileUseCase
import com.thept.app.domain.usecase.weight.AddWeightUseCase
import com.thept.app.domain.usecase.weight.GetWeightHistoryUseCase
import com.thept.app.domain.usecase.weight.GetWeightPredictionUseCase
import org.koin.dsl.module

/**
 * Koin module for repositories and use cases.
 */
val appModule = module {

    // ─── Repositories ───────────────────────────────────────────────────
    single<WeightRepository> { WeightRepositoryImpl(get()) }
    single<FoodRepository> { FoodRepositoryImpl(get(), get(), get()) }
    single<ExerciseRepository> { ExerciseRepositoryImpl(get()) }
    single<UserProfileRepository> { UserProfileRepositoryImpl(get()) }

    // ─── Weight Use Cases ───────────────────────────────────────────────
    factory { AddWeightUseCase(get()) }
    factory { GetWeightHistoryUseCase(get()) }
    factory { GetWeightPredictionUseCase(get()) }

    // ─── Food Use Cases ─────────────────────────────────────────────────
    factory { AddFoodEntryUseCase(get()) }
    factory { GetDailyFoodEntriesUseCase(get()) }
    factory { SearchFoodUseCase(get()) }
    factory { GetDailyCaloriesUseCase(get()) }

    // ─── Exercise Use Cases ─────────────────────────────────────────────
    factory { AddExerciseUseCase(get()) }
    factory { GetDailyExercisesUseCase(get()) }
    factory { GetWeeklyExerciseSummaryUseCase(get()) }

    // ─── Profile Use Cases ──────────────────────────────────────────────
    factory { GetUserProfileUseCase(get()) }
    factory { SaveUserProfileUseCase(get()) }
}
