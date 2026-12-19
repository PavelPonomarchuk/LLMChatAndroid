package ru.ponomarchuk.llmchat.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ru.ponomarchuk.llmchat.domain.model.Credentials
import ru.ponomarchuk.llmchat.domain.model.SessionStatus

interface AuthStorageRepository {
    /** Наблюдаемый статус сессии: используется для навигации и разлогина. */
    val sessionStatus: StateFlow<SessionStatus>

    /** Читает креды из защищённого хранилища и заполняет кэш. Вызывается один раз при старте. */
    suspend fun loadCredentials()

    /** true, если в кэше есть сохранённые креды. */
    fun isAuthorized(): Boolean

    fun getCredentials(): Credentials?

    suspend fun saveCredentials(credentials: Credentials)

    suspend fun removeCredentials()
}
