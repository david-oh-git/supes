package io.davidosemwota.supes.util

import io.davidosemwota.supes.models.SupesResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext


suspend fun <T> safeNetworkCall(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    call: suspend () -> SupesResult<T>
): SupesResult<T> = withContext(dispatcher) {
    try {
        call()
    } catch (e: Exception) {
        SupesResult.Error(e)
    }
}