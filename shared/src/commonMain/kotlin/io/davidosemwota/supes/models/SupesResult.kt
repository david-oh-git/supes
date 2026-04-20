package io.davidosemwota.supes.models

sealed class SupesResult<out T> {
    data class Success<T>(val data: T) : SupesResult<T>()
    data class Error(val exception: Throwable) : SupesResult<Nothing>()
}