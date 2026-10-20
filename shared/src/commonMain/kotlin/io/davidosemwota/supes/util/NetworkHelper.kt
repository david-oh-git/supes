package io.davidosemwota.supes.util

import io.davidosemwota.supes.domain.models.SupesError
import io.davidosemwota.supes.domain.models.SupesResult
import io.github.aakira.napier.Napier
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException


suspend fun <T> safeNetworkCall(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    call: suspend () -> SupesResult<T>
): SupesResult<T> = withContext(dispatcher) {
    try {
        call()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Napier.w("Network call failed: ${e.message}")
        SupesResult.Failure(e.toSupesError())
    }
}

internal fun Throwable.toSupesError(): SupesError = when (this) {
    is ResponseException -> when (response.status.value) {
        STATUS_UNAUTHORIZED, STATUS_FORBIDDEN -> SupesError.Unauthorized
        STATUS_NOT_FOUND -> SupesError.NotFound
        else -> SupesError.Unexpected(this)
    }

    is SerializationException -> SupesError.InvalidResponse
    is IOException -> SupesError.Network
    else -> SupesError.Unexpected(this)
}

private const val STATUS_UNAUTHORIZED = 401
private const val STATUS_FORBIDDEN = 403
private const val STATUS_NOT_FOUND = 404
