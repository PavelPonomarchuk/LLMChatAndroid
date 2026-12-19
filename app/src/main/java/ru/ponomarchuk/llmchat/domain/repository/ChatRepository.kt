package ru.ponomarchuk.llmchat.domain.repository

import ru.ponomarchuk.llmchat.domain.model.Chat
import ru.ponomarchuk.llmchat.domain.model.DataResult
import ru.ponomarchuk.llmchat.domain.model.Message
import ru.ponomarchuk.llmchat.domain.model.SentMessage

interface ChatRepository {
    suspend fun getChats(userId: Long): DataResult<List<Chat>>
    suspend fun getMessages(chatId: Long): DataResult<List<Message>>
    suspend fun createChat(message: String): DataResult<SentMessage>
    suspend fun sendMessage(chatId: Long, message: String): DataResult<Message>
}
