package io.davidosemwota.supes.features.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.davidosemwota.supes.models.SupesResult
import io.davidosemwota.supes.repositories.SuperHeroRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SearchViewModel(
    private val superHeroRepository: SuperHeroRepository,
) : ViewModel() {

    private val _state: MutableStateFlow<SearchState> = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState>
        get() = _state.asStateFlow()

    private val _action = MutableSharedFlow<SearchRouteActions>()
    val action: SharedFlow<SearchRouteActions> = _action.asSharedFlow()

    fun sendAction(action: SearchRouteActions) {
        viewModelScope.launch { _action.emit(action) }
    }

    fun onLoading(isLoading: Boolean) {
        _state.update {
            it.copy(isLoading = isLoading)
        }
    }

    fun onSearchTextChanged(text: String) {
        _state.update {
            it.copy(
                searchText = text,
                searchTextErrorState = false
            )
        }
    }

    fun onInvalidSearchText() {
        _state.update {
            it.copy(searchTextErrorState = true)
        }
    }

    fun search() {
        viewModelScope.launch {
            val currentState = _state.value
            if (!currentState.isSearchTextValid) {
                sendAction(SearchRouteActions.InvalidSearchText)
                return@launch
            }
            onLoading(true)
            when (val response = superHeroRepository.search(currentState.searchText)) {
                is SupesResult.Error -> {
                    onLoading(false)
                    sendAction(SearchRouteActions.ShowMessage(response.exception.localizedMessage ?: "Unknown error"))
                }
                is SupesResult.Success -> {
                    _state.update {
                        it.copy(
                            superHeroes = response.data.toImmutableList(),
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }
}