package io.davidosemwota.supes

import platform.Foundation.NSBundle

class IosSuperHeroKey : SuperHeroKey {

    override val key: String
        get() = NSBundle.mainBundle.infoDictionary
            ?.get("SUPER_HERO_API_KEY") as? String
            ?: throw IllegalStateException("SUPER_HERO_API_KEY not found in Info.plist")
}

actual fun getSuperHeroKey():SuperHeroKey = IosSuperHeroKey()