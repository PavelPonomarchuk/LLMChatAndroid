package ru.ponomarchuk.llmchat.data.repository

import ru.ponomarchuk.llmchat.core.network.apiCall
import ru.ponomarchuk.llmchat.data.mapper.toCredentialsOrNull
import ru.ponomarchuk.llmchat.data.remote.LLMChatApi
import ru.ponomarchuk.llmchat.data.remote.dto.AuthRequestDto
import ru.ponomarchuk.llmchat.data.remote.dto.AuthResponseDto
import ru.ponomarchuk.llmchat.domain.model.AuthResult
import ru.ponomarchuk.llmchat.domain.model.DataResult
import ru.ponomarchuk.llmchat.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: LLMChatApi,
) : AuthRepository {

    override suspend fun register(login: String, password: String): AuthResult =
        processRequest { api.register(AuthRequestDto(login = login, password = password)) }

    override suspend fun login(login: String, password: String): AuthResult =
        processRequest { api.login(AuthRequestDto(login = login, password = password)) }

    private suspend fun processRequest(
        request: suspend () -> retrofit2.Response<AuthResponseDto>,
    ): AuthResult =
        when (val result = apiCall(request)) {
            is DataResult.Success -> {
                val credentials = result.data.toCredentialsOrNull()
                if (credentials != null) {
                    AuthResult.Success(credentials)
                } else {
                    AuthResult.ApiError(result.data.message ?: DEFAULT_ERROR_MESSAGE)
                }
            }
            // Ошибки на экране авторизации не приводят к разлогину.
            is DataResult.Failure -> AuthResult.Unexpected
        }

    private companion object {
        const val DEFAULT_ERROR_MESSAGE = "Не удалось выполнить вход"
    }
}
