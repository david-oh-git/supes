package io.davidosemwota.supes.features.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.davidosemwota.supes.domain.models.SupesResult
import io.davidosemwota.supes.domain.repositories.SuperHeroRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val superHeroRepository: SuperHeroRepository,
) : ViewModel() {

    private val _state: MutableStateFlow<SearchState> = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private val _effect: Channel<SearchEffect> = Channel(Channel.BUFFERED)
    val effect: Flow<SearchEffect> = _effect.receiveAsFlow()

    private var searchJob: Job? = null

    fun onIntent(intent: SearchIntent) {
        _state.update { SearchReducer.reduce(it, intent) }

        when (intent) {
            is SearchIntent.QueryChanged -> Unit

            is SearchIntent.HeroSelected -> _effect.trySend(SearchEffect.NavigateToHero(intent.id))

            SearchIntent.SearchSubmitted -> search()
        }
    }

    private fun search() {
        val query = _state.value.query
        if (query.isBlank()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            when (val result = superHeroRepository.search(query)) {
                is SupesResult.Success -> _state.update { SearchReducer.reduce(it, result) }

                is SupesResult.Failure -> {
                    _state.update { SearchReducer.reduce(it, result) }
                    _effect.send(SearchEffect.ShowError(result.error))
                }
            }
        }
    }
}
