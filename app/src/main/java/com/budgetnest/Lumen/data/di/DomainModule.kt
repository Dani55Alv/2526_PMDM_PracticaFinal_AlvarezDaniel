package com.budgetnest.Lumen.data.di

import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
import org.koin.dsl.module

val domainModule = module {
    // 👈 Añade esto para que HomeViewModel pueda nacer
    factory { ImporteUseCases(get()) }
}

