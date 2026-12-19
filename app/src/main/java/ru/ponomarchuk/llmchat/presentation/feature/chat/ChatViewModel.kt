package ru.ponomarchuk.llmchat.presentation.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.ponomarchuk.llmchat.R
import ru.ponomarchuk.llmchat.domain.model.AppError
import ru.ponomarchuk.llmchat.domain.model.DataResult
import ru.ponomarchuk.llmchat.domain.model.Message
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository
import ru.ponomarchuk.llmchat.domain.repository.ChatRepository
import ru.ponomarchuk.llmchat.presentation.common.UiText
import ru.ponomarchuk.llmchat.presentation.common.formatMessageTime

class ChatViewModel(
    chatId: Long?,
    private val title: String?,
    private val chatRepository: ChatRepository,
    private val authStorageRepository: AuthStorageRepository,
    private val now: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private var currentChatId: Long? = chatId

    private val _state = MutableStateFlow<ChatState>(ChatState.Loading)
    val state: StateFlow<ChatState> = _state.asStateFlow()

    fun load() {
        val chatId = currentChatId
        if (chatId == null) {
            _state.value = ChatState.Content(
                title = title,
                messages = emptyList(),
                input = "",
                isSending = false,
            )
            return
        }
        viewModelScope.launch {
            _state.value = ChatState.Loading
            when (val result = chatRepository.getMessages(chatId)) {
                is DataResult.Success -> {
                    _state.value = ChatState.Content(
                        title = title,
                        messages = result.data.map { it.toUi(uid = replyUid(it)) },
                        input = "",
                        isSending = false,
                    )
                }
                is DataResult.Failure -> {
                    if (result.error == AppError.Forbidden) {
                        authStorageRepository.removeCredentials()
                    } else {
                        _state.value = ChatState.Error(UiText.Resource(R.string.error_generic))
                    }
                }
            }
        }
    }

    fun onInputChange(value: String) {
        updateContent { content ->
            if (content.isSending) content else content.copy(input = value)
        }
    }

    fun onSend() {
        val content = _state.value as? ChatState.Content ?: return
        val question = content.input.trim()
        if (question.isEmpty() || content.isSending) {
            return
        }

        val timestamp = now()
        val pending = MessageUi(
            uid = "local-$timestamp",
            text = question,
            time = formatMessageTime(timestamp),
            isQuestion = true,
        )
        _state.value = content.copy(
            messages = content.messages + pending,
            input = "",
            isSending = true,
        )

        viewModelScope.launch {
            val chatId = currentChatId
            val result = if (chatId == null) {
                chatRepository.createChat(question).also { sent ->
                    if (sent is DataResult.Success) {
                        currentChatId = sent.data.chatId
                    }
                }.mapToReply()
            } else {
                chatRepository.sendMessage(chatId, question)
            }

            when (result) {
                is DataResult.Success -> {
                    updateContent { current ->
                        current.copy(
                            messages = current.messages + result.data.toUi(uid = replyUid(result.data)),
                            isSending = false,
                        )
                    }
                }
                is DataResult.Failure -> {
                    if (result.error == AppError.Forbidden) {
                        authStorageRepository.removeCredentials()
                    }
                    // Другие ошибки: убираем заглушку и вопрос, возвращаем текст в поле ввода.
                    updateContent { current ->
                        current.copy(
                            messages = current.messages - pending,
                            input = question,
                            isSending = false,
                        )
                    }
                }
            }
        }
    }

    fun retry() = load()

    private fun replyUid(message: Message): String =
        message.id?.let { "server-$it" } ?: "reply-${now()}"

    private fun DataResult<ru.ponomarchuk.llmchat.domain.model.SentMessage>.mapToReply(): DataResult<Message> =
        when (this) {
            is DataResult.Success -> DataResult.Success(data.reply)
            is DataResult.Failure -> this
        }

    private inline fun updateContent(transform: (ChatState.Content) -> ChatState.Content) {
        val content = _state.value as? ChatState.Content ?: return
        _state.value = transform(content)
    }
}
