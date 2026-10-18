package io.davidosemwota.supes.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppearanceDto(
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("race")
    val race: String? = null,
    @SerialName("height")
    val height: List<String> = emptyList(),
    @SerialName("weight")
    val weight: List<String> = emptyList(),
    @SerialName("eye-color")
    val eyeColor: String? = null,
    @SerialName("hair-color")
    val hairColor: String? = null,
)
