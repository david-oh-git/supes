package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesResult
import io.davidosemwota.supes.domain.repositories.SuperHeroRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

internal class FakeSuperHeroRepository(
    private val result: (query: String) -> SupesResult<List<SuperHero>> = { SupesResult.Success(emptyList()) },
    private val delayMillis: Long = 0,
) : SuperHeroRepository {

    val receivedQueries = mutableListOf<String>()

    val searchCount: Int
        get() = receivedQueries.size

    override suspend fun search(query: String): SupesResult<List<SuperHero>> {
        receivedQueries += query
        if (delayMillis > 0) delay(delayMillis.milliseconds)
        return result(query)
    }

    override suspend fun save(superHero: SuperHero) = Unit

    override suspend fun delete(superHero: SuperHero) = Unit
}
