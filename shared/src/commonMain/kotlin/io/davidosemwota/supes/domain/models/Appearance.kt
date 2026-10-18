package io.davidosemwota.supes.domain.models


data class Appearance(
    val gender: String? = null,
    val race: String? = null,
    val height: List<String> = emptyList(),
    val weight: List<String> = emptyList(),
    val eyeColor: String? = null,
    val hairColor: String? = null,
)
