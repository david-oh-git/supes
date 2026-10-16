package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesError
import io.davidosemwota.supes.domain.models.SupesResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
internal class SearchViewModelTest : MainDispatcherTest() {

    private fun hero(id: String) = SuperHero(id = id, name = "Hero $id")

    private fun List<SuperHero>.ids() = map { it.id }

    private fun TestScope.collectEffects(
        viewModel: SearchViewModel,
        received: MutableList<SearchEffect>,
    ) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.collect { received += it }
        }
    }

    @Test
    fun blankSubmitSetsQueryErrorWithoutSearching() = runTest(dispatcher) {
        val repository = FakeSuperHeroRepository()
        val viewModel = SearchViewModel(repository)

        viewModel.onIntent(SearchIntent.QueryChanged("   "))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.queryError)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(0, repository.searchCount)
    }

    @Test
    fun queryChangedDoesNotSearch() = runTest(dispatcher) {
        val repository = FakeSuperHeroRepository()
        val viewModel = SearchViewModel(repository)

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        advanceUntilIdle()

        assertEquals(0, repository.searchCount)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun submitSetsLoadingImmediately() = runTest(dispatcher) {
        val viewModel = SearchViewModel(
            FakeSuperHeroRepository(
                result = { SupesResult.Success(listOf(hero("70"))) },
                delayMillis = 100,
            )
        )

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)

        assertTrue(viewModel.state.value.isLoading)

        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun validSubmitLoadsHeroes() = runTest(dispatcher) {
        val heroes = listOf(hero("70"))
        val viewModel = SearchViewModel(
            FakeSuperHeroRepository(result = { SupesResult.Success(heroes) })
        )

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertEquals(heroes, viewModel.state.value.heroes.toList())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun invalidThenValidSubmitRecovers() = runTest(dispatcher) {
        val repository = FakeSuperHeroRepository(
            result = { SupesResult.Success(listOf(hero("70"))) }
        )
        val viewModel = SearchViewModel(repository)

        viewModel.onIntent(SearchIntent.QueryChanged("   "))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        assertTrue(viewModel.state.value.queryError)

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        assertFalse(viewModel.state.value.queryError)
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertEquals(1, repository.searchCount)
        assertFalse(viewModel.state.value.queryError)
        assertTrue(viewModel.state.value.heroes.isNotEmpty())
    }

    @Test
    fun failureEmitsShowErrorAndStopsLoading() = runTest(dispatcher) {
        val viewModel = SearchViewModel(
            FakeSuperHeroRepository(result = { SupesResult.Failure(SupesError.NotFound) })
        )

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(SearchEffect.ShowError(SupesError.NotFound), viewModel.effect.first())
    }

    @Test
    fun everyErrorVariantIsForwarded() = runTest(dispatcher) {
        val errors = listOf(
            SupesError.NotFound,
            SupesError.Network,
            SupesError.Unauthorized,
            SupesError.InvalidResponse,
            SupesError.Unexpected(IllegalStateException("boom")),
        )

        errors.forEach { error ->
            val viewModel = SearchViewModel(
                FakeSuperHeroRepository(result = { SupesResult.Failure(error) })
            )

            viewModel.onIntent(SearchIntent.QueryChanged("batman"))
            viewModel.onIntent(SearchIntent.SearchSubmitted)
            advanceUntilIdle()

            assertEquals(SearchEffect.ShowError(error), viewModel.effect.first())
        }
    }

    @Test
    fun successEmitsNoEffect() = runTest(dispatcher) {
        val received = mutableListOf<SearchEffect>()
        val viewModel = SearchViewModel(
            FakeSuperHeroRepository(result = { SupesResult.Success(listOf(hero("70"))) })
        )
        collectEffects(viewModel, received)

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertTrue(received.isEmpty())
    }

    @Test
    fun errorEffectIsBufferedUntilCollected() = runTest(dispatcher) {
        val received = mutableListOf<SearchEffect>()
        val viewModel = SearchViewModel(
            FakeSuperHeroRepository(result = { SupesResult.Failure(SupesError.Network) })
        )

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        collectEffects(viewModel, received)
        advanceUntilIdle()

        assertEquals(
            listOf<SearchEffect>(SearchEffect.ShowError(SupesError.Network)),
            received.toList(),
        )
    }

    @Test
    fun heroSelectedEmitsNavigation() = runTest(dispatcher) {
        val viewModel = SearchViewModel(FakeSuperHeroRepository())

        viewModel.onIntent(SearchIntent.HeroSelected("70"))

        assertEquals(SearchEffect.NavigateToHero("70"), viewModel.effect.first())
    }

    @Test
    fun heroSelectedDoesNotSearch() = runTest(dispatcher) {
        val repository = FakeSuperHeroRepository()
        val viewModel = SearchViewModel(repository)

        viewModel.onIntent(SearchIntent.HeroSelected("70"))
        advanceUntilIdle()

        assertEquals(0, repository.searchCount)
    }

    @Test
    fun newSubmitSupersedesPreviousSearch() = runTest(dispatcher) {
        val repository = FakeSuperHeroRepository(
            result = { query -> SupesResult.Success(listOf(hero(query))) },
            delayMillis = 100,
        )
        val viewModel = SearchViewModel(repository)

        viewModel.onIntent(SearchIntent.QueryChanged("first"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        viewModel.onIntent(SearchIntent.QueryChanged("second"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertEquals(listOf("second"), repository.receivedQueries)
        assertEquals(listOf("second"), viewModel.state.value.heroes.ids())
    }

    @Test
    fun failureAfterSuccessPreservesHeroes() = runTest(dispatcher) {
        val heroes = listOf(hero("70"))
        var shouldFail = false
        val repository = FakeSuperHeroRepository(
            result = {
                if (shouldFail) SupesResult.Failure(SupesError.Network)
                else SupesResult.Success(heroes)
            }
        )
        val viewModel = SearchViewModel(repository)

        viewModel.onIntent(SearchIntent.QueryChanged("batman"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        shouldFail = true
        viewModel.onIntent(SearchIntent.QueryChanged("joker"))
        viewModel.onIntent(SearchIntent.SearchSubmitted)
        advanceUntilIdle()

        assertEquals(listOf("70"), viewModel.state.value.heroes.ids())
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(SearchEffect.ShowError(SupesError.Network), viewModel.effect.first())
    }
}
