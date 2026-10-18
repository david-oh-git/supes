package io.davidosemwota.supes.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertTrue

internal class SuperHeroApiRequestTest {

    @Test
    fun `query is url encoded in the request path`(): Unit = runBlocking {
        var requestedPath: String? = null

        val client = HttpClient(
            MockEngine { request ->
                requestedPath = request.url.encodedPath
                respond(
                    content = """{"response":"success","results":[]}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        ) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        SuperHeroApiImpl(client).search("bat man/hero")

        assertTrue(
            requestedPath.orEmpty().endsWith("/search/bat%20man%2Fhero"),
            "query was not encoded, path was: $requestedPath",
        )
    }
}
