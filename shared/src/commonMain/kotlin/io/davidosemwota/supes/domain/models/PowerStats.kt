package io.davidosemwota.supes.domain.models

import kotlinx.serialization.Serializable


@Serializable
data class PowerStats(
    val intelligence: String? = null,
    val strength: String? = null,
    val speed: String? = null,
    val durability: String? = null,
    val power: String? = null,
    val combat: String? = null,
)
