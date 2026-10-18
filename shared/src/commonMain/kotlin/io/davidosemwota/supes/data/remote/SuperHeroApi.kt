package io.davidosemwota.supes.data.remote

import io.davidosemwota.supes.data.remote.dto.SearchResponseDto

interface SuperHeroApi {

    suspend fun search(
        query: String,
    ): SearchResponseDto

}
