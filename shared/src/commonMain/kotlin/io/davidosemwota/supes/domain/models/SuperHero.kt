package io.davidosemwota.supes.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SuperHero(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("powerstats")
    val powerStats: PowerStats? = null,
    @SerialName("biography")
    val biography: Biography? = null,
    @SerialName("appearance")
    val appearance: Appearance? = null,
    @SerialName("work")
    val work: Work? = null,
    @SerialName("connections")
    val connections: Connections? = null,
    @SerialName("image")
    val image: Image? = null,
)

@Serializable
data class Image(val url: String)
