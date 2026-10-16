package io.davidosemwota.supes.features.search

sealed interface SearchIntent {

    data class QueryChanged(val query: String) : SearchIntent

    data object SearchSubmitted : SearchIntent

    data class HeroSelected(val id: String) : SearchIntent
}
