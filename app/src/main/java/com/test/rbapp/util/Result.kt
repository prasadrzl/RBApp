package com.test.rbapp.util

sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error(val type: ErrorType) : Result<Nothing>
}

enum class ErrorType {
    NETWORK,
    SERVER,
    NO_DATA,
    UNKNOWN,
}
