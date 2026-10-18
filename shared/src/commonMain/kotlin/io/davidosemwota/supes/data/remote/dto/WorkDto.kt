package io.davidosemwota.supes.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class WorkDto(
    val occupation: String? = null,
    val base: String? = null,
)
