package ru.ponomarchuk.llmchat.data.repository

import ru.ponomarchuk.llmchat.core.network.apiCall
import ru.ponomarchuk.llmchat.data.mapper.toDomain
import ru.ponomarchuk.llmchat.data.remote.LLMChatApi
import ru.ponomarchuk.llmchat.data.remote.dto.NewChatRequestDto
import ru.ponomarchuk.llmchat.data.remote.dto.SendMessageRequestDto
import ru.ponomarchuk.llmchat.domain.model.AppError
import ru.ponomarchuk.llmchat.domain.model.Chat
import ru.ponomarchuk.llmchat.domain.model.DataResult
import ru.ponomarchuk.llmchat.domain.model.Message
import ru.ponomarchuk.llmchat.domain.model.SentMessage
import ru.ponomarchuk.llmchat.domain.repository.ChatRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val api: LLMChatApi,
) : ChatRepository {

    override suspend fun getChats(userId: Long): DataResult<List<Chat>> =
        apiCall { api.getChats(userId) }.map { response ->
            response.chats.map { it.toDomain() }
        }

    override suspend fun getMessages(chatId: Long): DataResult<List<Message>> =
        apiCall { api.getMessages(chatId) }.map { response ->
            response.messages.map { it.toDomain() }.sortedBy { it.creationTime }
        }

    override suspend fun createChat(message: String): DataResult<SentMessage> =
        when (val result = apiCall { api.createChat(NewChatRequestDto(message = message)) }) {
            is DataResult.Success -> {
                val chatId = result.data.chatId
                if (chatId == null) {
                    DataResult.Failure(AppError.Unexpected)
                } else {
                    DataResult.Success(SentMessage(chatId = chatId, reply = result.data.toDomain()))
                }
            }
            is DataResult.Failure -> result
        }

    override suspend fun sendMessage(chatId: Long, message: String): DataResult<Message> =
        apiCall { api.sendMessage(SendMessageRequestDto(chatId = chatId, message = message)) }
            .map { it.toDomain() }

    private inline fun <T, R> DataResult<T>.map(transform: (T) -> R): DataResult<R> =
        when (this) {
            is DataResult.Success -> DataResult.Success(transform(data))
            is DataResult.Failure -> this
        }
}
