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

    // 1. Base de Datos y DAOs (Deben ser Single)
    single { LumenApp.database }
    single { get<AppDatabase>().usuarioDao() }
    single { get<AppDatabase>().importeDao() }

    // 2. Gestión de Sesión (Debe ser Single para que todos lean lo mismo)
    single<SessionManager> { SessionManagerImpl(androidContext()) }

    // 3. Repositorios (Cambiamos a factory para que no guarden basura de sesiones anteriores)
    factory<AuthRepository> { AuthTrueRepositoryImpl(get()) }
    factory<ImporteRepository> { ImporteRepositoryImpl(get(), get(), get()) }


// 2. Los DAOs
    single { get<AppDatabase>().usuarioDao() }
    single { get<AppDatabase>().importeDao() }
    single { get<AppDatabase>().graficoDao() }
}