
import Shared
import Testing
@testable import supes

@Suite("SearchReducer")
struct SearchReducerTests {

    @Test("Query change updates the query and clears the validation error")
    func queryChanged() {
        let hero = makeSuperHero(id: "1")

        let state = SearchReducer.reduce(
            state: SearchState(query: "old", queryError: true, heroes: [hero]),
            intent: .queryChanged("new")
        )

        #expect(state.query == "new")
        #expect(state.queryError == false)
        #expect(state.heroes == [hero])
    }

    @Test("Query change keeps an in-flight load untouched")
    func queryChangedWhileLoading() {
        let state = SearchReducer.reduce(
            state: SearchState(query: "old", isLoading: true),
            intent: .queryChanged("new")
        )

        #expect(state.isLoading)
    }

    @Test("Submitting a blank query sets the validation error", arguments: ["", " ", "   ", "\n\t\r"])
    func submitBlankQuery(query: String) {
        let state = SearchReducer.reduce(state: SearchState(query: query), intent: .searchSubmitted)

        #expect(state.queryError)
        #expect(state.isLoading == false)
    }

    @Test("Submitting a valid query starts loading and clears the error")
    func submitValidQuery() {
        let state = SearchReducer.reduce(
            state: SearchState(query: "batman", queryError: true),
            intent: .searchSubmitted
        )

        #expect(state.isLoading)
        #expect(state.queryError == false)
        #expect(state.query == "batman")
    }

    @Test("Hero selection leaves the state untouched")
    func heroSelected() {
        let initial = SearchState(query: "batman", heroes: [makeSuperHero()])

        #expect(SearchReducer.reduce(state: initial, intent: .heroSelected("1")) == initial)
    }

    @Test("Success replaces the heroes and stops loading")
    func success() {
        let heroes = [makeSuperHero(id: "1", name: "Batman"), makeSuperHero(id: "2", name: "Superman")]

        let state = SearchReducer.reduce(
            state: SearchState(query: "man", isLoading: true, heroes: [makeSuperHero(id: "old")]),
            result: successResult(heroes)
        )

        #expect(state.heroes == heroes)
        #expect(state.isLoading == false)
        #expect(state.query == "man")
    }

    @Test("Success with an empty list clears the previous heroes")
    func successWithNoHeroes() {
        let state = SearchReducer.reduce(
            state: SearchState(isLoading: true, heroes: [makeSuperHero()]),
            result: successResult([])
        )

        #expect(state.heroes.isEmpty)
        #expect(state.isLoading == false)
    }

    @Test("Success with a non-hero payload clears the heroes")
    func successWithUnexpectedPayload() {
        let state = SearchReducer.reduce(
            state: SearchState(isLoading: true, heroes: [makeSuperHero()]),
            result: SupesResultSuccess<NSArray>(data: ["not a hero"] as NSArray)
        )

        #expect(state.heroes.isEmpty)
        #expect(state.isLoading == false)
    }

    @Test("Failure stops loading and keeps the previous heroes")
    func failure() {
        let heroes = [makeSuperHero()]

        let state = SearchReducer.reduce(
            state: SearchState(isLoading: true, heroes: heroes),
            result: failureResult(SupesErrorNetwork())
        )

        #expect(state.heroes == heroes)
        #expect(state.isLoading == false)
    }
}
