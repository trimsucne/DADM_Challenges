package com.example.reto10.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reto10.auth.AuthManager
import com.example.reto10.auth.AuthUser
import com.example.reto10.data.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authManager = AuthManager(application)
    private val preferencesManager = PreferencesManager(application)

    private val _userState = MutableStateFlow(AuthUser())
    val userState: StateFlow<AuthUser> = _userState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun loginWithGoogleDelegated(context: Context) {
        viewModelScope.launch {
            val result = authManager.performGoogleSignIn(context)
            result.onSuccess { user ->
                _userState.update { user }
                preferencesManager.saveUserSession(user.email, user.displayName)
                _statusMessage.value = "¡Autenticación Exitosa con Google! Bienvenido ${user.displayName}."
            }.onFailure { error ->
                _statusMessage.value = "Autenticación Fallida: ${error.localizedMessage ?: "Error desconocido"}"
            }
        }
    }

    fun logout() {
        preferencesManager.clearUserSession()
        _userState.update { AuthUser() }
        _statusMessage.value = "Sesión cerrada correctamente."
    }

    fun dismissStatusMessage() {
        _statusMessage.value = null
    }
}
