package ru.ponomarchuk.llmchat.domain.model

data class Message(
    val id: Long?,
    val creationTime: Long,
    val text: String,
    val isQuestion: Boolean,
)
