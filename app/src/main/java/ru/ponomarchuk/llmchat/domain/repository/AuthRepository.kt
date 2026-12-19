package ru.ponomarchuk.llmchat.domain.repository

import ru.ponomarchuk.llmchat.domain.model.AuthResult

interface AuthRepository {
    suspend fun register(login: String, password: String): AuthResult
    suspend fun login(login: String, password: String): AuthResult
}
