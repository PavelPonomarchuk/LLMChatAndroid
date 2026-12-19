package ru.ponomarchuk.llmchat.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.ponomarchuk.llmchat.data.storage.CredentialsLocalSource
import ru.ponomarchuk.llmchat.domain.model.Credentials
import ru.ponomarchuk.llmchat.domain.model.SessionStatus
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthStorageRepositoryImpl @Inject constructor(
    private val localSource: CredentialsLocalSource,
) : AuthStorageRepository {

    @Volatile
    private var cache: Credentials? = null

    private val _sessionStatus = MutableStateFlow(SessionStatus.Unknown)
    override val sessionStatus: StateFlow<SessionStatus> = _sessionStatus.asStateFlow()

    override suspend fun loadCredentials() {
        cache = localSource.read()
        _sessionStatus.value = if (cache != null) SessionStatus.Authorized else SessionStatus.Unauthorized
    }

    override fun isAuthorized(): Boolean = cache != null

    override fun getCredentials(): Credentials? = cache

    override suspend fun saveCredentials(credentials: Credentials) {
        localSource.write(credentials)
        cache = credentials
        _sessionStatus.value = SessionStatus.Authorized
    }

    override suspend fun removeCredentials() {
        localSource.clear()
        cache = null
        _sessionStatus.value = SessionStatus.Unauthorized
    }
}
