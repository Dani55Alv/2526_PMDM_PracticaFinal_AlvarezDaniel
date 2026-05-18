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

//Gestiona el ciclo de vida de las pantallas este modulo koin
val presentationModule = module {

    viewModelOf(::SplashViewModel)

    viewModelOf(::LoginViewModel)

    viewModelOf(::RegisterViewModel)

    viewModelOf(::HomeViewModel)

    viewModelOf(::ProfileViewModel)

    viewModelOf(::GraficosViewModel)

    viewModelOf(::OnboardingViewModel)


}
