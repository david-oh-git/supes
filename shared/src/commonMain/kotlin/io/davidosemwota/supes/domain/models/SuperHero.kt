package io.davidosemwota.supes.domain.models


data class SuperHero(
    val id: String,
    val name: String,
    val powerStats: PowerStats? = null,
    val biography: Biography? = null,
    val appearance: Appearance? = null,
    val work: Work? = null,
    val connections: Connections? = null,
    val image: Image? = null,
)

data class Image(val url: String)
