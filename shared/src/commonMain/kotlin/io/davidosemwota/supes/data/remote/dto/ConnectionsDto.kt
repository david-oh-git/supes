package io.davidosemwota.supes.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class ConnectionsDto(
    @SerialName("group-affiliation")
    val groupAffiliation: String? = null,
    val relatives: String? = null,
)
