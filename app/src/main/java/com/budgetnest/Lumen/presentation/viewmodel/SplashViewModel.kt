package com.budgetnest.Lumen.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.SessionManagerImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SplashViewModel(
    context: Context,
    private val sessionManager: SessionManager = SessionManagerImpl(context)
) : ViewModel() {

    /** true si el usuario tiene sesión activa */
    val isUserLoggedIn: StateFlow<Boolean> = sessionManager.isUserLoggedIn()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

}