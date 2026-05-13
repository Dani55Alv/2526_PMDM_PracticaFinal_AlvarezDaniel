package com.budgetnest.Lumen.data.di

import com.budgetnest.Lumen.presentation.viewmodel.GraficosViewModel
import com.budgetnest.Lumen.presentation.viewmodel.HomeViewModel
import com.budgetnest.Lumen.presentation.viewmodel.LoginViewModel
import com.budgetnest.Lumen.presentation.viewmodel.ProfileViewModel
import com.budgetnest.Lumen.presentation.viewmodel.RegisterViewModel
import com.budgetnest.Lumen.presentation.viewmodel.SplashViewModel
import com.budgetnest.Lumen.presentation.viewmodel.OnboardingViewModel


import org.koin.core.module.dsl.viewModelOf
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/**
 * Módulo de Koin para la capa de PRESENTACIÓN
 *
 * Responsabilidades:
 * - Proveer ViewModels
 * - Gestionar el ciclo de vida vinculado a las pantallas
 *
 * Ciclos de vida:
 * - viewModel: Vinculado al ciclo de vida del Composable/Activity
 *
 * Nota: Los parámetros de navegación (como gameId en DetailViewModel)
 * se pasan directamente en la Screen con viewModel(parameters = { parametersOf(gameId) })
 */
val presentationModule = module {

    // SplashViewModel
    viewModelOf(::SplashViewModel)

    // LoginViewModel
    viewModelOf(::LoginViewModel)

    // RegisterViewModel
    viewModelOf(::RegisterViewModel)

    // HomeViewModel
    viewModelOf(::HomeViewModel)

    // ProfileViewModel
    viewModelOf(::ProfileViewModel)

    //GraficosViewModel
    viewModelOf(::GraficosViewModel)
    //OnBoarding
    viewModelOf(::OnboardingViewModel)


    // DetailViewModel (con parámetro gameId que se pasa desde la Screen)
   // viewModelOf(::DetailViewModel)  // Acepta parámetros dinámicos

    // LibraryViewModel
    ///viewModelOf(::LibraryViewModel)
}
