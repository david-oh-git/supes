package io.davidosemwota.supes.data.remote

import io.davidosemwota.supes.data.remote.dto.SearchResponseDto
import io.ktor.client.*

class SuperHeroApiImpl(
    private val httpClient: HttpClient,
) : SuperHeroApi {

    override suspend fun search(
        query: String
    ): SearchResponseDto = httpClient.searchHeroes(query)

    companion object {
        const val BASE_URL = "https://superheroapi.com/api/"
    }
}
