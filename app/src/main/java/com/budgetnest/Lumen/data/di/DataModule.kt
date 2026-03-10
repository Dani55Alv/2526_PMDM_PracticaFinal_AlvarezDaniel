package com.budgetnest.Lumen.data.di

import com.budgetnest.Lumen.LumenApp
import com.budgetnest.Lumen.data.local.AppDatabase
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import com.budgetnest.Lumen.data.repository.AuthTrueRepositoryImpl
import com.budgetnest.Lumen.data.repository.ImporteRepositoryImpl
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import com.budgetnest.Lumen.presentation.viewmodel.RegisterViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel // ESTE ES EL IMPORT CLAVE
import org.koin.dsl.module

val dataModule = module {

    // Proveer la base de datos (Singleton)
    single { LumenApp.database }

    // Proveer el DAO sacándolo de la base de datos
    single { get<AppDatabase>().usuarioDao() }

    // Proveer SessionManager (Usa androidContext() para las SharedPreferences)
    single<SessionManager> { SessionManagerImpl(androidContext()) }

    // Proveer el Repositorio (Koin le pasa el DAO automáticamente con get())
    single<AuthRepository> { AuthTrueRepositoryImpl(get()) }


    single { LumenApp.database.importeDao() }

    single<ImporteRepository> { ImporteRepositoryImpl(get()) }

    }