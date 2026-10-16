package io.davidosemwota.supes.domain.models

import kotlinx.serialization.Serializable


@Serializable
data class Work(
    val occupation: String? = null,
    val base: String? = null,
)
