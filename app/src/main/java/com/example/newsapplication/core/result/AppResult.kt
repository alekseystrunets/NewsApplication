package com.example.newsapplication.core.result

import androidx.annotation.StringRes

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(
        @StringRes val messageRes: Int,
        val cause: Throwable? = null
    ) : AppResult<Nothing>

    val isSuccess: Boolean get() = this is Success
}

inline fun <T> AppResult<T>.getOrNull(): T? = (this as? AppResult.Success)?.data

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}
