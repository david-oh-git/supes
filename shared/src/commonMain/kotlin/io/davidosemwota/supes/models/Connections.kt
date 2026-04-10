package io.davidosemwota.supes.models

import kotlinx.serialization.SerialName

data class Connections(
    @SerialName("group-affiliation")
    val groupAffiliation: String? = null,
    val relatives: String? = null,
)
