package ru.ponomarchuk.llmchat.presentation.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.ponomarchuk.llmchat.R
import ru.ponomarchuk.llmchat.domain.model.AuthResult
import ru.ponomarchuk.llmchat.domain.repository.AuthRepository
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository
import ru.ponomarchuk.llmchat.presentation.common.UiText

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val authStorageRepository: AuthStorageRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Input())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun onLoginChange(value: String) {
        updateInput { it.copy(login = value, loginError = false) }
    }

    fun onPasswordChange(value: String) {
        updateInput { it.copy(password = value, passwordError = false) }
    }

    fun onLogin() = submit(register = false)

    fun onRegister() = submit(register = true)

    fun onRetry() {
        _state.value = AuthState.Input()
    }

    private fun submit(register: Boolean) {
        val input = _state.value as? AuthState.Input ?: return
        val login = input.login.trim()
        val password = input.password
        val isLoginEmpty = login.isEmpty()
        val isPasswordEmpty = password.isEmpty()
        if (isLoginEmpty || isPasswordEmpty) {
            _state.value = input.copy(
                loginError = isLoginEmpty,
                passwordError = isPasswordEmpty,
            )
            return
        }

        _state.value = input.copy(
            login = login,
            isSubmitting = true,
            loginError = false,
            passwordError = false,
        )
        viewModelScope.launch {
            val result = if (register) {
                authRepository.register(login, password)
            } else {
                authRepository.login(login, password)
            }
            when (result) {
                is AuthResult.Success -> {
                    authStorageRepository.saveCredentials(result.credentials)
                }
                is AuthResult.ApiError -> {
                    _state.value = AuthState.Error(UiText.Dynamic(result.message))
                }
                AuthResult.Unexpected -> {
                    _state.value = AuthState.Error(UiText.Resource(R.string.error_generic))
                }
            }
        }
    }

    private inline fun updateInput(transform: (AuthState.Input) -> AuthState.Input) {
        val input = _state.value as? AuthState.Input ?: return
        _state.value = transform(input)
    }
}
