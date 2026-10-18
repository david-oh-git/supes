package io.davidosemwota.supes.data.repositories

import io.davidosemwota.supes.common.NETWORK_TAG
import io.davidosemwota.supes.data.remote.mapper.toDomain
import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesError
import io.davidosemwota.supes.domain.models.SupesResult
import io.davidosemwota.supes.domain.repositories.SuperHeroRepository
import io.davidosemwota.supes.data.remote.SuperHeroApi
import io.davidosemwota.supes.util.safeNetworkCall
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineDispatcher

class SuperHeroRepositoryImpl(
    private val dispatcher: CoroutineDispatcher,
    private val superHeroApi: SuperHeroApi
) : SuperHeroRepository {

    override suspend fun search(query: String): SupesResult<List<SuperHero>> {
        if (query.isBlank()) return SupesResult.Success(emptyList())

        return safeNetworkCall(dispatcher) {
            val response = superHeroApi.search(query)
            when (response.response) {
                RESPONSE_SUCCESS -> SupesResult.Success(response.results.orEmpty().map { it.toDomain() })

                RESPONSE_ERROR -> {
                    Napier.w("Search rejected: ${response.error}", null, NETWORK_TAG)
                    SupesResult.Failure(SupesError.NotFound)
                }

                else -> {
                    Napier.w("Unexpected response: ${response.response}", null, NETWORK_TAG)
                    SupesResult.Failure(SupesError.InvalidResponse)
                }
            }
        }
    }

    override suspend fun save(superHero: SuperHero) {
        TODO("Not yet implemented")
    }

    override suspend fun delete(superHero: SuperHero) {
        TODO("Not yet implemented")
    }

    private companion object {
        const val RESPONSE_SUCCESS = "success"
        const val RESPONSE_ERROR = "error"
    }
}
