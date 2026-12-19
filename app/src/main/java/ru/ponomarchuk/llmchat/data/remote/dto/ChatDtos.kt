package ru.ponomarchuk.llmchat.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatsResponseDto(
    val chats: List<ChatDto> = emptyList(),
)

@Serializable
data class ChatDto(
    val id: Long,
    val title: String,
)

@Serializable
data class MessagesResponseDto(
    val messages: List<MessageDto> = emptyList(),
)

@Serializable
data class MessageDto(
    val id: Long,
    @SerialName("creation_time") val creationTime: Long,
    val text: String,
    @SerialName("is_question") val isQuestion: Boolean,
    @SerialName("chat_id") val chatId: Long? = null,
)

@Serializable
data class NewChatRequestDto(
    val message: String,
)

@Serializable
data class SendMessageRequestDto(
    @SerialName("chat_id") val chatId: Long,
    val message: String,
)
