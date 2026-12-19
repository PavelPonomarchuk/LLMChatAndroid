package ru.ponomarchuk.llmchat.domain.model

sealed interface AppError {
    /** HTTP 403 — невалидные креды, требуется разлогин. */
    data object Forbidden : AppError

    /** HTTP 401 — показываем общую ошибку. */
    data object Unauthorized : AppError

    /** Прочие 4xx/5xx. */
    data class Http(val code: Int) : AppError

    /** Ошибка сети или таймаут. */
    data object Network : AppError

    /** Некорректный ответ или неожиданная ошибка. */
    data object Unexpected : AppError
}
