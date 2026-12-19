package ru.ponomarchuk.llmchat.presentation.feature.chat

import ru.ponomarchuk.llmchat.domain.model.Message
import ru.ponomarchuk.llmchat.presentation.common.formatMessageTime

fun Message.toUi(uid: String): MessageUi = MessageUi(
    uid = uid,
    text = text,
    time = formatMessageTime(creationTime),
    isQuestion = isQuestion,
)
