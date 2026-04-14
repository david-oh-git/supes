package io.davidosemwota.supes

import io.davidosemwota.supes.shared.BuildConfig


class AndroidSuperHeroKey : SuperHeroKey {

    override val key: String
        get() = BuildConfig.SUPERHERO_API_KEY
}

actual fun getSuperHeroKey():SuperHeroKey = AndroidSuperHeroKey()