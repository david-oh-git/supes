package io.davidosemwota.supes.domain.models

sealed class SupesResult<out T> {
    data class Success<T>(val data: T) : SupesResult<T>()
    data class Failure(val error: SupesError) : SupesResult<Nothing>()

    val isFailure: Boolean
        get() = this is Failure

    fun error(): SupesError? = when (this) {
        is Failure -> error
        else -> null
    }

}
