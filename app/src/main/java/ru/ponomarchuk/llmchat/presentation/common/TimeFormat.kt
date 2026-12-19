package ru.ponomarchuk.llmchat.presentation.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val PATTERN = "dd.MM.yy HH:mm"

/** Форматирует время сообщения в таймзоне устройства. */
fun formatMessageTime(epochMillis: Long): String =
    SimpleDateFormat(PATTERN, Locale.getDefault())
        .apply { timeZone = TimeZone.getDefault() }
        .format(Date(epochMillis))
