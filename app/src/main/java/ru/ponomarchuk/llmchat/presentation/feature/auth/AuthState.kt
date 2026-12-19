package ru.ponomarchuk.llmchat.presentation.feature.auth

import ru.ponomarchuk.llmchat.presentation.common.UiText

sealed interface AuthState {
    data class Input(
        val login: String = "",
        val password: String = "",
        val loginError: Boolean = false,
        val passwordError: Boolean = false,
        val isSubmitting: Boolean = false,
    ) : AuthState

    data class Error(val message: UiText) : AuthState
}
