package ru.ponomarchuk.llmchat.data.mapper

import ru.ponomarchuk.llmchat.data.remote.dto.AuthResponseDto
import ru.ponomarchuk.llmchat.data.remote.dto.ChatDto
import ru.ponomarchuk.llmchat.data.remote.dto.MessageDto
import ru.ponomarchuk.llmchat.domain.model.Chat
import ru.ponomarchuk.llmchat.domain.model.Credentials
import ru.ponomarchuk.llmchat.domain.model.Message

private const val STATUS_SUCCESS = "Success"

fun ChatDto.toDomain(): Chat = Chat(id = id, title = title)

fun MessageDto.toDomain(): Message = Message(
    id = id,
    creationTime = creationTime,
    text = text,
    isQuestion = isQuestion,
)

/** Возвращает креды, только если api ответил статусом Success и приложил id и токен. */
fun AuthResponseDto.toCredentialsOrNull(): Credentials? {
    val userId = userId
    val token = accessToken
    return if (status == STATUS_SUCCESS && userId != null && token != null) {
        Credentials(userId = userId, token = token)
    } else {
        null
    }
}
