package io.davidosemwota.supes.util

import kotlin.test.Test
import kotlin.test.assertTrue

internal class JsonLoaderTest {

    @Test
    fun `file returns non empty string`() {
        val jsonResponse = loadJsonResource("search_response.json")

        assertTrue(jsonResponse.isNotEmpty())
    }
}