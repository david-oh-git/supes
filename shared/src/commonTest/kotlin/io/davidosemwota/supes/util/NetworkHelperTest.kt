package io.davidosemwota.supes.util

import io.davidosemwota.supes.domain.models.SupesError
import io.davidosemwota.supes.domain.models.SupesResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class NetworkHelperTest {

    @Test
    fun `cancellation is rethrown instead of being reported as a failure`(): Unit = runBlocking {
        assertFailsWith<CancellationException> {
            safeNetworkCall<Unit>(Dispatchers.Unconfined) {
                throw CancellationException("cancelled")
            }
        }
    }

    @Test
    fun `io failure maps to network`(): Unit = runBlocking {
        val result = safeNetworkCall<Unit>(Dispatchers.Unconfined) {
            throw IOException("offline")
        }

        assertEquals(SupesResult.Failure(SupesError.Network), result)
    }

    @Test
    fun `serialization failure maps to invalid response`(): Unit = runBlocking {
        val result = safeNetworkCall<Unit>(Dispatchers.Unconfined) {
            throw SerializationException("malformed body")
        }

        assertEquals(SupesResult.Failure(SupesError.InvalidResponse), result)
    }

    @Test
    fun `unexpected failure keeps its cause`(): Unit = runBlocking {
        val cause = IllegalStateException("boom")

        val result = safeNetworkCall<Unit>(Dispatchers.Unconfined) { throw cause }

        assertEquals(SupesResult.Failure(SupesError.Unexpected(cause)), result)
    }

    @Test
    fun `unauthorized status maps to unauthorized`(): Unit = runBlocking {
        assertEquals(SupesError.Unauthorized, responseException(HttpStatusCode.Unauthorized).toSupesError())
    }

    @Test
    fun `forbidden status maps to unauthorized`(): Unit = runBlocking {
        assertEquals(SupesError.Unauthorized, responseException(HttpStatusCode.Forbidden).toSupesError())
    }

    @Test
    fun `not found status maps to not found`(): Unit = runBlocking {
        assertEquals(SupesError.NotFound, responseException(HttpStatusCode.NotFound).toSupesError())
    }

    @Test
    fun `server error status maps to unexpected`(): Unit = runBlocking {
        val error = responseException(HttpStatusCode.InternalServerError).toSupesError()

        assertEquals(SupesError.Unexpected::class, error::class)
    }

    private suspend fun responseException(status: HttpStatusCode): ResponseException {
        val client = HttpClient(MockEngine { respond(content = "", status = status) }) {
            expectSuccess = true
        }

        return try {
            client.get("https://example.com")
            throw AssertionError("expected a ResponseException for $status")
        } catch (e: ResponseException) {
            e
        }
    }
}
