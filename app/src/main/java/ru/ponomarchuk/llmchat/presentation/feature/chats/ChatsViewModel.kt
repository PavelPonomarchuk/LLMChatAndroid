package ru.ponomarchuk.llmchat.presentation.feature.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.ponomarchuk.llmchat.R
import ru.ponomarchuk.llmchat.domain.model.AppError
import ru.ponomarchuk.llmchat.domain.model.DataResult
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository
import ru.ponomarchuk.llmchat.domain.repository.ChatRepository
import ru.ponomarchuk.llmchat.presentation.common.UiText

class ChatsViewModel(
    private val chatRepository: ChatRepository,
    private val authStorageRepository: AuthStorageRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ChatsState>(ChatsState.Loading)
    val state: StateFlow<ChatsState> = _state.asStateFlow()

    private val _logoutDialogVisible = MutableStateFlow(false)
    val logoutDialogVisible: StateFlow<Boolean> = _logoutDialogVisible.asStateFlow()

    fun load() {
        val credentials = authStorageRepository.getCredentials()
        if (credentials == null) {
            return
        }
        _state.value = ChatsState.Loading
        viewModelScope.launch {
            when (val result = chatRepository.getChats(credentials.userId)) {
                is DataResult.Success -> {
                    _state.value = ChatsState.Content(result.data.map { it.toUi() })
                }
                is DataResult.Failure -> {
                    if (result.error == AppError.Forbidden) {
                        authStorageRepository.removeCredentials()
                    } else {
                        _state.value = ChatsState.Error(UiText.Resource(R.string.error_generic))
                    }
                }
            }
        }
    }

    fun retry() = load()

    fun onLogoutClick() {
        _logoutDialogVisible.value = true
    }

    fun onLogoutDismiss() {
        _logoutDialogVisible.value = false
    }

    fun onLogoutConfirm() {
        _logoutDialogVisible.value = false
        viewModelScope.launch {
            authStorageRepository.removeCredentials()
        }
    }
}
