package io.davidosemwota.supes

import io.github.aakira.napier.Napier

fun logError(message: String, tag: String? = null) {
    Napier.e(message, null, tag)
}

fun logDebug(message: String, tag: String? = null) {
    Napier.d(message, null, tag)
}
