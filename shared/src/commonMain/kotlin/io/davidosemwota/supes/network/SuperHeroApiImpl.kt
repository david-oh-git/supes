package io.davidosemwota.supes.network

import io.davidosemwota.supes.domain.models.SearchResponse
import io.ktor.client.*

class SuperHeroApiImpl(
    private val httpClient: HttpClient,
) : SuperHeroApi {

    override suspend fun search(
        query: String
    ): SearchResponse = httpClient.searchHeroes(query)

    companion object {
        const val BASE_URL = "https://superheroapi.com/api/"
    }
}
