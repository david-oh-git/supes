package io.davidosemwota.supes.util

import dev.icerock.moko.resources.uiFont
import io.davidosemwota.supes.MokoRes
import platform.UIKit.UIFont

object IosResourceProvider {

    fun notoSansRegular(size: Double): UIFont {
        return MokoRes.fonts.notosans_var_font.uiFont(withSize = size)
    }

    fun notoSansItalic(size: Double): UIFont {
        return MokoRes.fonts.notosans_italic_var_font.uiFont(withSize = size)
    }
}