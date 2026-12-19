package ru.ponomarchuk.llmchat.domain.model

sealed interface AuthResult {
    data class Success(val credentials: Credentials) : AuthResult

    /** HTTP 200 со статусом Error — текст сообщения пришёл от api. */
    data class ApiError(val message: String) : AuthResult

    data object Unexpected : AuthResult
}
