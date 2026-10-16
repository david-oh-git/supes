package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesResult
import kotlinx.collections.immutable.toImmutableList

internal object SearchReducer {

    fun reduce(state: SearchState, intent: SearchIntent): SearchState = when (intent) {
        is SearchIntent.QueryChanged -> state.copy(query = intent.query, queryError = false)

        SearchIntent.SearchSubmitted -> if (state.query.isBlank()) {
            state.copy(queryError = true)
        } else {
            state.copy(isLoading = true, queryError = false)
        }

        is SearchIntent.HeroSelected -> state
    }

    fun reduce(state: SearchState, result: SupesResult<List<SuperHero>>): SearchState = when (result) {
        is SupesResult.Success -> state.copy(
            heroes = result.data.toImmutableList(),
            isLoading = false,
        )

        is SupesResult.Failure -> state.copy(isLoading = false)
    }
}
