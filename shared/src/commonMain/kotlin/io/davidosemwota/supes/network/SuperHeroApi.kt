package io.davidosemwota.supes.network

import io.davidosemwota.supes.domain.models.SearchResponse

interface SuperHeroApi {

    suspend fun search(
        query: String,
    ): SearchResponse

}