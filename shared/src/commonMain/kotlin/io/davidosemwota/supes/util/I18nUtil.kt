package io.davidosemwota.supes.util

import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.StringDesc
import io.davidosemwota.supes.MokoRes
import io.davidosemwota.supes.domain.models.SupesError

object I18nUtil {

    fun getWelcomeMessage(): StringDesc = StringDesc.Resource(MokoRes.strings.welcome_msg)

    fun getSearchHint(): StringDesc = StringDesc.Resource(MokoRes.strings.search_hint)

    fun getSearchButtonDescription(): StringDesc = StringDesc.Resource(MokoRes.strings.search_button_desc)

    fun getHeroesTitle(): StringDesc = StringDesc.Resource(MokoRes.strings.heroes_title)

    fun getSearchQueryError(): StringDesc = StringDesc.Resource(MokoRes.strings.search_query_error)

    fun getClearButtonLabel(): StringDesc = StringDesc.Resource(MokoRes.strings.clear_btn_label)

    fun getErrorMessage(error: SupesError): StringDesc = when (error) {
        SupesError.NotFound -> StringDesc.Resource(MokoRes.strings.hero_not_found)
        SupesError.Network -> StringDesc.Resource(MokoRes.strings.network_error)
        SupesError.Unauthorized -> StringDesc.Resource(MokoRes.strings.auth_error)
        SupesError.InvalidResponse -> StringDesc.Resource(MokoRes.strings.generic_error)
        is SupesError.Unexpected -> StringDesc.Resource(MokoRes.strings.generic_error)
    }
}
