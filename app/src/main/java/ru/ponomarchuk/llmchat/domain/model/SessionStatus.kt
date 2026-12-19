package ru.ponomarchuk.llmchat.domain.model

enum class SessionStatus {
    /** Креды ещё не загружены из хранилища. */
    Unknown,
    Authorized,
    Unauthorized,
}
