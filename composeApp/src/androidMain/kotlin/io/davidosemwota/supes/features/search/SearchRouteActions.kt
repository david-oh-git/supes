package io.davidosemwota.supes.features.search

sealed interface SearchRouteActions {

    data object Search : SearchRouteActions
    data class OnSearchTextChange(val text: String) : SearchRouteActions

    data class NavigateToSuperHero(val id: Int) : SearchRouteActions

    data class ShowMessage(val message: String) : SearchRouteActions

    // TODO : move to events
    data object InvalidSearchText : SearchRouteActions
}


fun onAction(
    action: SearchRouteActions,
    onNavigateToSuperHeroRoute: (id: Int) -> Unit,
    showMessage: (String) -> Unit,
    viewModel: SearchViewModel,
) {
    when (action) {
        SearchRouteActions.Search -> {
            viewModel.search()
        }
        SearchRouteActions.InvalidSearchText -> {
            viewModel.onInvalidSearchText()
        }
        is SearchRouteActions.OnSearchTextChange -> {
            viewModel.onSearchTextChanged(action.text)
        }

        is SearchRouteActions.NavigateToSuperHero -> {
            onNavigateToSuperHeroRoute(action.id)
        }
        is SearchRouteActions.ShowMessage -> {
            showMessage(action.message)
        }
    }
}