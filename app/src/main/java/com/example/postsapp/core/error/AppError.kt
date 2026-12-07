package com.example.postsapp.core.error

sealed interface AppError {
    data object NoInternet : AppError
    data object Timeout : AppError
    data class Http(val code: Int, val message: String? = null) : AppError
    data object Serialization : AppError
    data class Unknown(val throwable: Throwable? = null) : AppError
}

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}