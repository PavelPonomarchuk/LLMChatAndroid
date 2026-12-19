package ru.ponomarchuk.llmchat.presentation.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository

class SplashViewModel(
    private val authStorageRepository: AuthStorageRepository,
    private val minimumDurationMillis: Long = MIN_DURATION_MILLIS,
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            coroutineScope {
                val minimumDelay = async { delay(minimumDurationMillis) }
                authStorageRepository.loadCredentials()
                minimumDelay.await()
            }
            _state.value = SplashState.Finished(isAuthorized = authStorageRepository.isAuthorized())
        }
    }

    private companion object {
        const val MIN_DURATION_MILLIS = 2_000L
    }
}
