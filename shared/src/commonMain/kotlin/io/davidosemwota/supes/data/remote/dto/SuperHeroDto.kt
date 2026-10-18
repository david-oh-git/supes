package io.davidosemwota.supes.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SuperHeroDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("powerstats")
    val powerStats: PowerStatsDto? = null,
    @SerialName("biography")
    val biography: BiographyDto? = null,
    @SerialName("appearance")
    val appearance: AppearanceDto? = null,
    @SerialName("work")
    val work: WorkDto? = null,
    @SerialName("connections")
    val connections: ConnectionsDto? = null,
    @SerialName("image")
    val image: ImageDto? = null,
)

@Serializable
data class ImageDto(val url: String)
