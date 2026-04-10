package io.davidosemwota.supes

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform