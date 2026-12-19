package ru.ponomarchuk.llmchat.presentation.feature.chats

import ru.ponomarchuk.llmchat.presentation.common.UiText

data class ChatListItemUi(
    val id: Long,
    val title: String,
)

sealed interface ChatsState {
    data object Loading : ChatsState
    data class Error(val message: UiText) : ChatsState
    data class Content(val chats: List<ChatListItemUi>) : ChatsState
}
