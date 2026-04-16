package io.davidosemwota.supes.network

import io.davidosemwota.supes.util.loadJsonResource
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

internal class SuperHeroApiTest {

    private lateinit var httpClient: HttpClient
    private lateinit var api: SuperHeroApi


    @BeforeTest
    fun setup() {
        val searchResponse = loadJsonResource("search_response.json")



        val mockEngine = MockEngine { _ ->
            respond(
                content = ByteReadChannel(searchResponse),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    useAlternativeNames = false
                })
            }
        }

        api = SuperHeroApiImpl(
            dispatcher = Dispatchers.Unconfined,
            httpClient = httpClient,
        )
    }

    @Test
    fun `test search`(): Unit  = runBlocking {

        val searchResult = api.search("iron-man")

        assertNotNull(searchResult.results)
        assertTrue(searchResult.results.isNotEmpty())
    }
}