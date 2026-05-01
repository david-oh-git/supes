package io.davidosemwota.supes.network

import io.davidosemwota.supes.getSuperHeroKey
import io.davidosemwota.supes.network.SuperHeroApiImpl.Companion.BASE_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get


internal suspend inline fun <reified T> HttpClient.searchHeroes(
    query: String
): T = get("${BASE_URL}${getSuperHeroKey().key}/search/$query").body()