package io.davidosemwota.supes.repositories

import io.davidosemwota.supes.models.SuperHero
import io.davidosemwota.supes.models.SupesResult

interface SuperHeroRepository {

    suspend fun search(
        query: String,
    ): SupesResult<List<SuperHero>>

    suspend fun save(superHero: SuperHero)

    suspend fun delete(superHero: SuperHero)

}