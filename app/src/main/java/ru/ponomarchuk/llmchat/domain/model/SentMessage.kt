package ru.ponomarchuk.llmchat.domain.model

data class SentMessage(
    val chatId: Long,
    val reply: Message,
)
