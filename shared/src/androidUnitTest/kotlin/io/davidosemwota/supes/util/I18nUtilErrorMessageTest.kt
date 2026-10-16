package io.davidosemwota.supes.util

import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.StringDesc
import io.davidosemwota.supes.MokoRes
import io.davidosemwota.supes.domain.models.SupesError
import kotlin.test.Test
import kotlin.test.assertEquals

internal class I18nUtilErrorMessageTest {

    @Test
    fun `each error maps to its own message`() {
        assertEquals(
            StringDesc.Resource(MokoRes.strings.hero_not_found),
            I18nUtil.getErrorMessage(SupesError.NotFound),
        )
        assertEquals(
            StringDesc.Resource(MokoRes.strings.network_error),
            I18nUtil.getErrorMessage(SupesError.Network),
        )
        assertEquals(
            StringDesc.Resource(MokoRes.strings.auth_error),
            I18nUtil.getErrorMessage(SupesError.Unauthorized),
        )
        assertEquals(
            StringDesc.Resource(MokoRes.strings.generic_error),
            I18nUtil.getErrorMessage(SupesError.InvalidResponse),
        )
        assertEquals(
            StringDesc.Resource(MokoRes.strings.generic_error),
            I18nUtil.getErrorMessage(SupesError.Unexpected(RuntimeException("boom"))),
        )
    }
}
