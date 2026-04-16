package io.davidosemwota.supes.network

import io.davidosemwota.supes.models.SearchResponse

interface SuperHeroApi {

    suspend fun search(
        query: String,
    ): SearchResponse

}