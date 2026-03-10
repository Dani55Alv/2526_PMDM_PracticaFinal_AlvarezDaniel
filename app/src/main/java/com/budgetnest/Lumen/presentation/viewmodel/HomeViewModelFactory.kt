//package com.budgetnest.Lumen.presentation.viewmodel
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import com.budgetnest.Lumen.domain.repository.ImporteRepository
//import com.budgetnest.Lumen.domain.usecase.ImporteUseCases
//
//class HomeViewModelFactory(
//    private val repository: ImporteRepository
//) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
//            // 1. Creamos el UseCase usando el repositorio
//            val useCases = ImporteUseCases(repository)
//            // 2. Se lo pasamos al ViewModel
//            @Suppress("UNCHECKED_CAST")
//            return HomeViewModel(useCases) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}