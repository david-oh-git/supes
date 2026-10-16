package io.davidosemwota.supes.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SearchResponse(
    @SerialName("response")
    val response: String? = null,
    @SerialName("error")
    val error: String? = null,
    @SerialName("results-for")
    val searchQuery: String? = null,
    @SerialName("results")
    val results: List<SuperHero>? = null
)
