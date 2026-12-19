package ru.ponomarchuk.llmchat.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthRequestDto(
    val login: String,
    val password: String,
)

@Serializable
data class AuthResponseDto(
    val status: String,
    @SerialName("user_id") val userId: Long? = null,
    @SerialName("access_token") val accessToken: String? = null,
    val message: String? = null,
)
