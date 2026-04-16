package io.davidosemwota.supes.network

import io.davidosemwota.supes.getSuperHeroKey
import io.davidosemwota.supes.models.SearchResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SuperHeroApiImpl(
    private val dispatcher: CoroutineDispatcher,
    private val httpClient: HttpClient,
) : SuperHeroApi {

    override suspend fun search(
        query: String
    ): SearchResponse  = withContext(dispatcher) {
        return@withContext  httpClient.get("${BASE_URL}${getSuperHeroKey().key}/search/$query").body()
    }

    companion object {
        const val BASE_URL = "https://https://superheroapi.com/api/"
    }
}