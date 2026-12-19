package ru.ponomarchuk.llmchat.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object AuthRoute

@Serializable
data object ChatsRoute

@Serializable
data class ChatRoute(
    val chatId: Long? = null,
    val title: String? = null,
)
