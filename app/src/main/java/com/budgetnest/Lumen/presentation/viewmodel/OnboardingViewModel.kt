package com.budgetnest.Lumen.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.budgetnest.Lumen.data.local.SessionManager

class OnboardingViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    suspend fun markOnboardingSeen() {
        sessionManager.setOnboardingSeen()
    }
}
