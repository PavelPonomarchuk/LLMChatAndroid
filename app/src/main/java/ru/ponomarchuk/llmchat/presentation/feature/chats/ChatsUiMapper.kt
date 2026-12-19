package ru.ponomarchuk.llmchat.presentation.feature.chats

import ru.ponomarchuk.llmchat.domain.model.Chat

fun Chat.toUi(): ChatListItemUi = ChatListItemUi(id = id, title = title)
