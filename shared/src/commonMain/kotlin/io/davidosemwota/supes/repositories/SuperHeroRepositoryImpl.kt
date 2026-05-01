package io.davidosemwota.supes.repositories

import io.davidosemwota.supes.models.SuperHero
import io.davidosemwota.supes.models.SupesResult
import io.davidosemwota.supes.network.SuperHeroApi
import io.davidosemwota.supes.network.SupesNetworkException
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SuperHeroRepositoryImpl(
    private val dispatcher: CoroutineDispatcher,
    private val superHeroApi: SuperHeroApi
) : SuperHeroRepository {

    override suspend fun search(query: String): SupesResult<List<SuperHero>> = withContext(dispatcher) {
        return@withContext try {
            val response = superHeroApi.search(query)
            if (response.error != null) {
                return@withContext SupesResult.Error(SupesNetworkException(response.error))
            }

            Napier.d { "Success: ${response.results?.size}" }

            SupesResult.Success(response.results ?: emptyList())
        } catch (e: Throwable) {
            SupesResult.Error(e)
        }
    }

    override suspend fun save(superHero: SuperHero) = withContext(dispatcher) {
        TODO("Not yet implemented")
    }

    override suspend fun delete(superHero: SuperHero) = withContext(dispatcher) {
        TODO("Not yet implemented")
    }
}