package io.davidosemwota.supes.data.repositories

import io.davidosemwota.supes.data.remote.dto.SearchResponseDto
import io.davidosemwota.supes.data.remote.dto.SuperHeroDto
import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.SupesError
import io.davidosemwota.supes.domain.models.SupesResult
import io.davidosemwota.supes.data.remote.SuperHeroApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SuperHeroRepositoryImplTest {

    @Test
    fun `successful search returns the heroes`(): Unit = runBlocking {
        val hero = SuperHero(id = "69", name = "Batman")
        val api = FakeSuperHeroApi(
            response = SearchResponseDto(
                response = "success",
                results = listOf(SuperHeroDto(id = "69", name = "Batman"))
            )
        )

        val result = repository(api).search("batman")

        assertEquals(SupesResult.Success(listOf(hero)), result)
    }

    @Test
    fun `successful search with no results returns an empty list`(): Unit = runBlocking {
        val api = FakeSuperHeroApi(response = SearchResponseDto(response = "success"))

        val result = repository(api).search("batman")

        assertEquals(SupesResult.Success(emptyList()), result)
    }

    @Test
    fun `api error payload is reported as not found`(): Unit = runBlocking {
        val api = FakeSuperHeroApi(
            response = SearchResponseDto(
                response = "error",
                error = "character with given name not found"
            )
        )

        val result = repository(api).search("batman")

        assertEquals(SupesResult.Failure(SupesError.NotFound), result)
    }

    @Test
    fun `unrecognised response is reported as an invalid response not an empty success`(): Unit =
        runBlocking {
            val api = FakeSuperHeroApi(response = SearchResponseDto(response = null))

            val result = repository(api).search("batman")

            assertEquals(SupesResult.Failure(SupesError.InvalidResponse), result)
        }

    @Test
    fun `blank query short circuits without hitting the api`(): Unit = runBlocking {
        val api = FakeSuperHeroApi(response = SearchResponseDto(response = "success"))

        val result = repository(api).search("   ")

        assertEquals(SupesResult.Success(emptyList()), result)
        assertEquals(0, api.searchCalls)
    }

    @Test
    fun `thrown exception is mapped instead of leaking the throwable`(): Unit = runBlocking {
        val api = FakeSuperHeroApi(failure = IllegalStateException("boom"))

        val result = repository(api).search("batman")

        assertEquals(SupesError.Unexpected::class, (result as SupesResult.Failure).error::class)
    }

    @Test
    fun `cancellation is rethrown rather than turned into a failure`(): Unit = runBlocking {
        val api = FakeSuperHeroApi(failure = CancellationException("cancelled"))

        var cancelled = false
        try {
            repository(api).search("batman")
        } catch (e: CancellationException) {
            cancelled = true
        }

        assertEquals(true, cancelled)
    }

    private fun repository(api: SuperHeroApi): SuperHeroRepositoryImpl =
        SuperHeroRepositoryImpl(dispatcher = Dispatchers.Unconfined, superHeroApi = api)

    private class FakeSuperHeroApi(
        private val response: SearchResponseDto? = null,
        private val failure: Throwable? = null,
    ) : SuperHeroApi {

        var searchCalls: Int = 0
            private set

        override suspend fun search(query: String): SearchResponseDto {
            searchCalls++
            failure?.let { throw it }
            return response ?: SearchResponseDto(response = "success")
        }
    }
}
