package io.davidosemwota.supes.models

sealed interface SupesError {

    data object NotFound : SupesError

    data object Network : SupesError

    data object Unauthorized : SupesError

    data object InvalidResponse : SupesError

    data class Unexpected(val cause: Throwable) : SupesError
}
