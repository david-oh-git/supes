package io.davidosemwota.supes.network

import io.davidosemwota.supes.data.remote.dto.SearchResponseDto

interface SuperHeroApi {

    suspend fun search(
        query: String,
    ): SearchResponseDto

}
