package io.davidosemwota.supes


interface SuperHeroKey {
    val key: String
}

expect fun getSuperHeroKey(): SuperHeroKey