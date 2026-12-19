package ru.ponomarchuk.llmchat.core.network

import kotlinx.coroutines.CancellationException
import retrofit2.Response
import ru.ponomarchuk.llmchat.domain.model.AppError
import ru.ponomarchuk.llmchat.domain.model.DataResult
import java.io.IOException

/** Единая точка обработки ответов api и сетевых ошибок. */
suspend fun <T : Any> apiCall(block: suspend () -> Response<T>): DataResult<T> =
    try {
        val response = block()
        val body = response.body()
        when {
            response.isSuccessful && body != null -> DataResult.Success(body)
            response.code() == 403 -> DataResult.Failure(AppError.Forbidden)
            response.code() == 401 -> DataResult.Failure(AppError.Unauthorized)
            response.isSuccessful -> DataResult.Failure(AppError.Unexpected)
            else -> DataResult.Failure(AppError.Http(response.code()))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        DataResult.Failure(AppError.Network)
    } catch (e: Exception) {
        DataResult.Failure(AppError.Unexpected)
    }
