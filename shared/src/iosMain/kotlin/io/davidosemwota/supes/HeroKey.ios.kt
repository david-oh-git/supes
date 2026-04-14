package io.davidosemwota.supes

import platform.Foundation.NSBundle

class IosSuperHeroKey : SuperHeroKey {

    override val key: String
        get() = NSBundle.mainBundle.infoDictionary
            ?.get("SUPERHERO_API_KEY") as? String
            ?: throw IllegalStateException("SUPERHERO_API_KEY not found in Info.plist")
}

actual fun getSuperHeroKey():SuperHeroKey = IosSuperHeroKey()