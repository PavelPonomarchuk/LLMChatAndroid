package ru.ponomarchuk.llmchat.presentation.feature.chat

import ru.ponomarchuk.llmchat.presentation.common.UiText

data class MessageUi(
    val uid: String,
    val text: String,
    val time: String,
    val isQuestion: Boolean,
)

sealed interface ChatState {
    data object Loading : ChatState
    data class Error(val message: UiText) : ChatState
    data class Content(
        val title: String?,
        val messages: List<MessageUi>,
        val input: String,
        val isSending: Boolean,
    ) : ChatState
}
