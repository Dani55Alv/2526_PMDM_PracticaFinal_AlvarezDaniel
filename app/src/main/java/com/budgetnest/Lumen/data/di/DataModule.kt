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
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel // ESTE ES EL IMPORT CLAVE
import org.koin.dsl.module

val dataModule = module {

    // 1. Base de Datos y DAOs (Deben ser Single)
    single { LumenApp.database }

    single { get<AppDatabase>().usuarioDao() }
    single { get<AppDatabase>().importeDao() }
    single { get<AppDatabase>().graficoDao() }


    // 2. Gestión de Sesión (Debe ser Single para que todos lean lo mismo)
    single<SessionManager> { SessionManagerImpl(androidContext()) }

    //Nube supabase
    single<SupabaseClient> {
        io.github.jan.supabase.createSupabaseClient(
            supabaseUrl = "https://mwcnpzsksruhlcmalmlz.supabase.co",
            supabaseKey = "sb_publishable_gmT1D6xVI__sAlYjxzVelQ_3ftsL3vu"
        ) {
            install(Postgrest)
            install(Auth){ }
        }
    }



    // 3. Repositorios (Cambiamos a factory para que no guarden basura de sesiones anteriores)

    factory<AuthRepository> {
        AuthTrueRepositoryImpl(get(), get(), get(), get())
    }

    factory<ImporteRepository> { ImporteRepositoryImpl(get(), get(), get(), get<SupabaseClient>())}


}