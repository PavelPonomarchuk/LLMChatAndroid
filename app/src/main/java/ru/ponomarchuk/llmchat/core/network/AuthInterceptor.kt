package ru.ponomarchuk.llmchat.core.network

import okhttp3.Interceptor
import okhttp3.Response
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository

/** Добавляет Bearer-токен к запросу, если сохранены креды. */
class AuthInterceptor(
    private val authStorageRepository: AuthStorageRepository,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = authStorageRepository.getCredentials()?.token
            ?: return chain.proceed(chain.request())
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(request)
    }
}
