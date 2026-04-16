package io.davidosemwota.supes.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SuperHero(
    val id: String,
    val name: String,
    @SerialName("powerstats")
    val powerStats: PowerStats? = null,
    val biography: Biography? = null,
    val appearance: Appearance? = null,
    val work: Work? = null,
    val connections: Connections? = null,
    val image: Image? = null,
)

@Serializable
data class Image(val url: String)
