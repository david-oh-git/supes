package io.davidosemwota.supes.network

import io.davidosemwota.supes.models.SearchResponse
import io.ktor.client.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SuperHeroApiImpl(
    private val dispatcher: CoroutineDispatcher,
    private val httpClient: HttpClient,
) : SuperHeroApi {

    override suspend fun search(
        query: String
    ): SearchResponse = withContext(dispatcher) {
        return@withContext  httpClient.searchHeroes(query)
    }

    companion object {
        const val BASE_URL = "https://superheroapi.com/api/"
    }
}