package io.davidosemwota.supes.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SearchResponseDto(
    @SerialName("response")
    val response: String? = null,
    @SerialName("error")
    val error: String? = null,
    @SerialName("results-for")
    val searchQuery: String? = null,
    @SerialName("results")
    val results: List<SuperHeroDto>? = null
)
