package ru.ponomarchuk.llmchat.presentation.feature.splash

sealed interface SplashState {
    data object Loading : SplashState
    data class Finished(val isAuthorized: Boolean) : SplashState
}
