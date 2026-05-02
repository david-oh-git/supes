package io.davidosemwota.supes.util

import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.StringDesc
import io.davidosemwota.supes.MokoRes

object I18nUtil {

    fun getWelcomeMessage(): StringDesc = StringDesc.Resource(MokoRes.strings.welcome_msg)

    fun getSearchHint(): StringDesc = StringDesc.Resource(MokoRes.strings.search_hint)

    fun getSearchButtonDescription(): StringDesc = StringDesc.Resource(MokoRes.strings.search_button_desc)

    fun getHeroesTitle(): StringDesc = StringDesc.Resource(MokoRes.strings.heroes_title)
}