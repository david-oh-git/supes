package io.davidosemwota.supes.models

import kotlinx.serialization.Serializable


@Serializable
data class Work(
    val occupation: String? = null,
    val base: String? = null,
)
