package io.davidosemwota.supes.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class PowerStatsDto(
    val intelligence: String? = null,
    val strength: String? = null,
    val speed: String? = null,
    val durability: String? = null,
    val power: String? = null,
    val combat: String? = null,
)
