package ru.ponomarchuk.llmchat.core.network

import ru.ponomarchuk.llmchat.BuildConfig

object ApiConfig {
    const val BASE_URL = BuildConfig.BASE_URL

    const val CONNECT_TIMEOUT_SECONDS = 20L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L

    /** Ответ LLM может формироваться долго, поэтому для этих эндпойнтов таймаут увеличен. */
    const val LLM_READ_TIMEOUT_SECONDS = 120L

    val LLM_ENDPOINTS = listOf("/chats/chat/new", "/chats/chat/send")
}
