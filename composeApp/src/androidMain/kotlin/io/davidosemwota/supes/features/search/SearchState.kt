package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.domain.models.SuperHero
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class SearchState(
    val query: String = "",
    val queryError: Boolean = false,
    val isLoading: Boolean = false,
    val heroes: ImmutableList<SuperHero> = persistentListOf(),
)
