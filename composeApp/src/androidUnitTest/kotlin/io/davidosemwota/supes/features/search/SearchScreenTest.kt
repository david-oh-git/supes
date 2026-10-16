package io.davidosemwota.supes.features.search

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.test.core.app.ApplicationProvider
import io.davidosemwota.supes.domain.models.Connections
import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.util.I18nUtil
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
internal class SearchScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val welcomeMessage = I18nUtil.getWelcomeMessage().toString(context)
    private val searchHint = I18nUtil.getSearchHint().toString(context)
    private val searchButtonDescription = I18nUtil.getSearchButtonDescription().toString(context)
    private val heroesTitle = I18nUtil.getHeroesTitle().toString(context)

    private fun hero(id: String, name: String) = SuperHero(
        id = id,
        name = name,
        connections = Connections(groupAffiliation = "Justice League"),
    )

    private fun setContent(
        state: SearchState,
        onIntent: (SearchIntent) -> Unit = {},
    ) {
        composeRule.setContent {
            SearchScreen(state = state, onIntent = onIntent)
        }
    }

    @Test
    fun rendersWelcomeMessageAndSearchField() {
        setContent(SearchState())

        composeRule.onNodeWithText(welcomeMessage).assertExists()
        composeRule.onNode(hasSetTextAction()).assertExists()
        composeRule.onNodeWithContentDescription(searchButtonDescription).assertExists()
    }

    @Test
    fun typingEmitsQueryChanged() {
        val intents = mutableListOf<SearchIntent>()
        setContent(SearchState(), intents::add)

        composeRule.onNode(hasSetTextAction()).performTextInput("batman")

        assertEquals(SearchIntent.QueryChanged("batman"), intents.last())
    }

    @Test
    fun tappingSearchIconEmitsSearchSubmitted() {
        val intents = mutableListOf<SearchIntent>()
        setContent(SearchState(query = "batman"), intents::add)

        composeRule.onNodeWithContentDescription(searchButtonDescription).performClick()

        assertEquals(listOf<SearchIntent>(SearchIntent.SearchSubmitted), intents)
    }

    @Test
    fun imeSearchActionEmitsSearchSubmitted() {
        val intents = mutableListOf<SearchIntent>()
        setContent(SearchState(query = "batman"), intents::add)

        composeRule.onNode(hasSetTextAction()).requestFocus()
        composeRule.onNode(hasSetTextAction()).performImeAction()

        assertTrue(intents.contains(SearchIntent.SearchSubmitted))
    }

    @Test
    fun loadingDisablesSearchField() {
        composeRule.mainClock.autoAdvance = false
        setContent(SearchState(query = "batman", isLoading = true))

        composeRule.onNodeWithText("batman").assertIsNotEnabled()
    }

    @Test
    fun loadingHidesPreviouslyLoadedHeroes() {
        composeRule.mainClock.autoAdvance = false
        setContent(
            SearchState(
                query = "batman",
                isLoading = true,
                heroes = persistentListOf(hero("70", "Batman")),
            )
        )

        composeRule.onNodeWithText("Batman").assertDoesNotExist()
        composeRule.onNodeWithText(heroesTitle).assertDoesNotExist()
    }

    @Test
    fun displaysHeroesWhenNotLoading() {
        setContent(
            SearchState(
                query = "batman",
                heroes = persistentListOf(hero("70", "Batman"), hero("71", "Robin")),
            )
        )

        composeRule.onNodeWithText("Batman").assertExists()
        composeRule.onNodeWithText("Robin").assertExists()
        composeRule.onNodeWithText(heroesTitle).assertExists()
    }

    @Test
    fun tappingHeroEmitsHeroSelectedWithStringId() {
        val intents = mutableListOf<SearchIntent>()
        setContent(
            SearchState(query = "batman", heroes = persistentListOf(hero("70", "Batman"))),
            intents::add,
        )

        composeRule.onNodeWithText("Batman").performClick()

        assertEquals(listOf<SearchIntent>(SearchIntent.HeroSelected("70")), intents)
    }

    @Test
    fun emptyResultsRenderNoHeroList() {
        setContent(SearchState(query = "zzzz"))

        composeRule.onNodeWithText(heroesTitle).assertDoesNotExist()
    }

    @Test
    fun queryErrorIsReflectedInSearchField() {
        setContent(SearchState(query = "   ", queryError = true))

        composeRule.onNodeWithText(searchHint, substring = true).assertExists()
        composeRule.onNode(hasSetTextAction()).assertExists()
    }
}
