package com.budgetnest.Lumen.data.di

import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import org.koin.dsl.module

// Registra los casos de uso en el módulo Koin
val domainModule = module {

    factory { ImporteUseCases(get()) }
}

