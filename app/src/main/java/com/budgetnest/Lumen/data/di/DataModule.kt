package com.budgetnest.Lumen.data.di

import com.budgetnest.Lumen.LumenApp
import com.budgetnest.Lumen.data.local.AppDatabase
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import com.budgetnest.Lumen.data.repository.AuthTrueRepositoryImpl
import com.budgetnest.Lumen.data.repository.ImporteRepositoryImpl
import com.budgetnest.Lumen.domain.repository.AuthRepository
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {

    // Base de Datos local Room sqlite
    single { LumenApp.database }

    //DAOs
    single { get<AppDatabase>().usuarioDao() }
    single { get<AppDatabase>().importeDao() }
    single { get<AppDatabase>().graficoDao() }


    // Gestión de Sesión
    single<SessionManager> { SessionManagerImpl(androidContext()) }

    //Nube supabase, la conexión con nuestro servidor online.
    single<SupabaseClient> {
        io.github.jan.supabase.createSupabaseClient(
            supabaseUrl = "https://mwcnpzsksruhlcmalmlz.supabase.co",
            supabaseKey = "sb_publishable_gmT1D6xVI__sAlYjxzVelQ_3ftsL3vu"
        ) {
            install(Postgrest)
            install(Auth){ }
        }
    }



    // Repositorio de Importes que necesita obtener sus daos y el  supabase
    factory<AuthRepository> {
        AuthTrueRepositoryImpl(get(), get())
    }

    factory<ImporteRepository> { ImporteRepositoryImpl(get(), get(), get(), get<SupabaseClient>())}


}