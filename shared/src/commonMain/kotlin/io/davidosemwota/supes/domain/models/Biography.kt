package io.davidosemwota.supes.domain.models


data class Biography(
    val fullName: String? = null,
    val alterEgos: String? = null,
    val aliases: List<String> = emptyList(),
    val placeOfBirth: String? = null,
    val firstAppearance: String? = null,
    val publisher: String? = null,
    val alignment: String? = null,
)
