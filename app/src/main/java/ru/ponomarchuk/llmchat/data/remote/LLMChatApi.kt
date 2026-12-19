package ru.ponomarchuk.llmchat.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import ru.ponomarchuk.llmchat.data.remote.dto.AuthRequestDto
import ru.ponomarchuk.llmchat.data.remote.dto.AuthResponseDto
import ru.ponomarchuk.llmchat.data.remote.dto.ChatsResponseDto
import ru.ponomarchuk.llmchat.data.remote.dto.MessageDto
import ru.ponomarchuk.llmchat.data.remote.dto.MessagesResponseDto
import ru.ponomarchuk.llmchat.data.remote.dto.NewChatRequestDto
import ru.ponomarchuk.llmchat.data.remote.dto.SendMessageRequestDto

interface LLMChatApi {

    @POST("auth/register")
    suspend fun register(@Body body: AuthRequestDto): Response<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(@Body body: AuthRequestDto): Response<AuthResponseDto>

    @GET("chats/{userId}")
    suspend fun getChats(@Path("userId") userId: Long): Response<ChatsResponseDto>

    @GET("chats/chat/{chatId}")
    suspend fun getMessages(@Path("chatId") chatId: Long): Response<MessagesResponseDto>

    @POST("chats/chat/new")
    suspend fun createChat(@Body body: NewChatRequestDto): Response<MessageDto>

    @POST("chats/chat/send")
    suspend fun sendMessage(@Body body: SendMessageRequestDto): Response<MessageDto>
}
