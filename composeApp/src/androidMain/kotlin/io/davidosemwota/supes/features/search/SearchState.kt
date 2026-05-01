package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.models.SuperHero
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class SearchState(
    val searchText: String = "",
    val searchTextErrorState: Boolean = false,
    val isLoading: Boolean = false,
    val superHeroes: ImmutableList<SuperHero> = persistentListOf(),
) {
    val isSearchTextValid: Boolean
        get() = !searchTextErrorState && searchText.isNotEmpty()
}
