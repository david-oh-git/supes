package io.davidosemwota.supes.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SearchResponse(
    val response: String? = null,
    @SerialName("results-for")
    val searchQuery: String? = null,
    val results: List<SuperHero>? = null
)
