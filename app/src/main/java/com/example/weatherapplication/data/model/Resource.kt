package com.example.weatherapplication.data.model

sealed class Resource<T>(
    open val data: T? = null,
    open val message: String? = null,
    open val isCachedData: Boolean = false,
) {
    data class Success<T>(
        override val data: T,
        override val message: String? = null,
    ) : Resource<T>(data = data, message = message)

    data class Loading<T>(
        override val data: T? = null,
    ) : Resource<T>(data = data)

    data class Error<T>(
        override val message: String,
        override val data: T? = null,
        override val isCachedData: Boolean = false,
    ) : Resource<T>(data = data, message = message, isCachedData = isCachedData)
}
