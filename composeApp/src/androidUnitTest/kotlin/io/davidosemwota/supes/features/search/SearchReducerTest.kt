package io.davidosemwota.supes.features.search

import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesError
import io.davidosemwota.supes.domain.models.SupesResult
import kotlinx.collections.immutable.toImmutableList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SearchReducerTest {

    private fun hero(id: String) = SuperHero(id = id, name = "Hero $id")

    private fun List<SuperHero>.ids() = map { it.id }

    @Test
    fun queryChangedUpdatesQueryAndClearsError() {
        val state = SearchState(query = "bat", queryError = true)

        val result = SearchReducer.reduce(state, SearchIntent.QueryChanged("batman"))

        assertEquals("batman", result.query)
        assertFalse(result.queryError)
    }

    @Test
    fun queryChangedWithEmptyQueryClearsError() {
        val state = SearchState(query = "batman", queryError = true)

        val result = SearchReducer.reduce(state, SearchIntent.QueryChanged(""))

        assertEquals("", result.query)
        assertFalse(result.queryError)
    }

    @Test
    fun queryChangedKeepsWhitespaceWithoutValidating() {
        val state = SearchState(query = "batman")

        val result = SearchReducer.reduce(state, SearchIntent.QueryChanged("   "))

        assertEquals("   ", result.query)
        assertFalse(result.queryError)
    }

    @Test
    fun blankSubmitSetsQueryErrorWithoutLoading() {
        val state = SearchState(query = "   ")

        val result = SearchReducer.reduce(state, SearchIntent.SearchSubmitted)

        assertTrue(result.queryError)
        assertFalse(result.isLoading)
    }

    @Test
    fun blankSubmitOnErroredStateStaysErrored() {
        val state = SearchState(query = "", queryError = true)

        val result = SearchReducer.reduce(state, SearchIntent.SearchSubmitted)

        assertTrue(result.queryError)
        assertFalse(result.isLoading)
    }

    @Test
    fun validSubmitStartsLoading() {
        val state = SearchState(query = "batman")

        val result = SearchReducer.reduce(state, SearchIntent.SearchSubmitted)

        assertTrue(result.isLoading)
        assertFalse(result.queryError)
    }

    @Test
    fun validSubmitClearsPreviousQueryError() {
        val state = SearchState(query = "batman", queryError = true)

        val result = SearchReducer.reduce(state, SearchIntent.SearchSubmitted)

        assertTrue(result.isLoading)
        assertFalse(result.queryError)
    }

    @Test
    fun heroSelectedLeavesStateUntouched() {
        val state = SearchState(query = "batman", isLoading = true)

        assertEquals(state, SearchReducer.reduce(state, SearchIntent.HeroSelected("70")))
    }

    @Test
    fun heroSelectedDoesNotTouchQueryOrHeroes() {
        val state = SearchState(
            query = "batman",
            heroes = listOf(hero("70")).toImmutableList(),
        )

        val result = SearchReducer.reduce(state, SearchIntent.HeroSelected("70"))

        assertEquals("batman", result.query)
        assertEquals(listOf("70"), result.heroes.ids())
    }

    @Test
    fun successReplacesExistingHeroes() {
        val state = SearchState(
            query = "batman",
            isLoading = true,
            heroes = listOf(hero("70")).toImmutableList(),
        )
        val heroes = listOf(hero("1"), hero("2"))

        val result = SearchReducer.reduce(state, SupesResult.Success(heroes))

        assertEquals(listOf("1", "2"), result.heroes.ids())
        assertFalse(result.isLoading)
    }

    @Test
    fun successWithEmptyResultsClearsLoading() {
        val state = SearchState(
            query = "zzzz",
            isLoading = true,
            heroes = listOf(hero("70")).toImmutableList(),
        )

        val result = SearchReducer.reduce(state, SupesResult.Success(emptyList()))

        assertTrue(result.heroes.isEmpty())
        assertFalse(result.isLoading)
    }

    @Test
    fun failureStopsLoading() {
        val state = SearchState(query = "batman", isLoading = true)

        val result = SearchReducer.reduce(state, SupesResult.Failure(SupesError.NotFound))

        assertFalse(result.isLoading)
    }

    @Test
    fun failurePreservesPreviouslyLoadedHeroes() {
        val state = SearchState(
            query = "batman",
            isLoading = true,
            heroes = listOf(hero("70")).toImmutableList(),
        )

        val result = SearchReducer.reduce(state, SupesResult.Failure(SupesError.Network))

        assertEquals(listOf("70"), result.heroes.ids())
        assertFalse(result.isLoading)
    }
}
