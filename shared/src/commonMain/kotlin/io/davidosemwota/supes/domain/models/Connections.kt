package io.davidosemwota.supes.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Connections(
    @SerialName("group-affiliation")
    val groupAffiliation: String? = null,
    val relatives: String? = null,
)
