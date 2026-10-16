package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.domain.models.SupesError

sealed interface SearchEffect {

    data class NavigateToHero(val id: String) : SearchEffect

    data class ShowError(val error: SupesError) : SearchEffect
}
