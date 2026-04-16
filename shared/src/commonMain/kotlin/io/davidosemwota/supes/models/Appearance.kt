package io.davidosemwota.supes.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Appearance(
    val gender: String? = null,
    val race: String? = null,
    val height: List<String> = emptyList(),
    val weight: List<String> = emptyList(),
    @SerialName("eye-color")
    val eyeColor: String? = null,
    @SerialName("hair-color")
    val hairColor: String? = null,
)
