package com.example.postsapp.core.network

import com.example.postsapp.core.error.AppError
import com.example.postsapp.core.error.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.io.InterruptedIOException

object ApiErrorMapper {
    fun map(throwable: Throwable): AppError = when (throwable) {
        is UnknownHostException,
        is ConnectException -> AppError.NoInternet
        is SocketTimeoutException,
        is InterruptedIOException -> AppError.Timeout
        is HttpException -> AppError.Http(
            code = throwable.code(),
            message = throwable.message(),
        )
        is SerializationException -> AppError.Serialization
        is IOException -> AppError.NoInternet
        else -> AppError.Unknown(throwable)
    }
}

suspend inline fun <T> safeApiCall(
    crossinline block: suspend () -> T,
): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    AppResult.Error(ApiErrorMapper.map(e))
}