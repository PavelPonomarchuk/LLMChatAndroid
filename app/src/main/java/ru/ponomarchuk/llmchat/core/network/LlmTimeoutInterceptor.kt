package ru.ponomarchuk.llmchat.core.network

import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit

/** Увеличивает read-timeout только для эндпойнтов с LLM. */
class LlmTimeoutInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val isLlmEndpoint = ApiConfig.LLM_ENDPOINTS.any { path.endsWith(it) }
        return if (isLlmEndpoint) {
            chain.withReadTimeout(ApiConfig.LLM_READ_TIMEOUT_SECONDS.toInt(), TimeUnit.SECONDS)
                .proceed(request)
        } else {
            chain.proceed(request)
        }
    }
}
