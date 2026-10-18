package io.davidosemwota.supes.data.remote

import io.davidosemwota.supes.getSuperHeroKey
import io.davidosemwota.supes.data.remote.SuperHeroApiImpl.Companion.BASE_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.encodeURLPathPart


internal suspend inline fun <reified T> HttpClient.searchHeroes(
    query: String
): T = get("${BASE_URL}${getSuperHeroKey().key}/search/${query.encodeURLPathPart()}").body()
