package io.davidosemwota.supes.domain.repositories

import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesResult

interface SuperHeroRepository {

    suspend fun search(
        query: String,
    ): SupesResult<List<SuperHero>>

    suspend fun save(superHero: SuperHero)

    suspend fun delete(superHero: SuperHero)

}