package com.thept.app.core.di

import com.thept.app.presentation.dashboard.DashboardViewModel
import com.thept.app.presentation.exercise.ExerciseViewModel
import com.thept.app.presentation.food.FoodViewModel
import com.thept.app.presentation.profile.ProfileViewModel
import com.thept.app.presentation.weight.WeightViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for all ViewModels.
 */
val viewModelModule = module {
    viewModel { DashboardViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { WeightViewModel(get(), get(), get(), get()) }
    viewModel { FoodViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { ExerciseViewModel(get(), get(), get(), get(), get()) }
    viewModel { ProfileViewModel(get(), get()) }
}
