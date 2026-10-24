import Testing
@testable import supes

@Suite("SearchState")
struct SearchStateTests {

    @Test("Defaults to an empty, idle state")
    func defaults() {
        let state = SearchState()

        #expect(state.query.isEmpty)
        #expect(state.queryError == false)
        #expect(state.isLoading == false)
        #expect(state.heroes.isEmpty)
    }

    @Test("Value equality covers every field")
    func equality() {
        #expect(SearchState() == SearchState())

        #expect(SearchState(query: "batman") != SearchState())
        #expect(SearchState(queryError: true) != SearchState())
        #expect(SearchState(isLoading: true) != SearchState())
        #expect(SearchState(heroes: [makeSuperHero()]) != SearchState())

        #expect(SearchState(heroes: [makeSuperHero()]) == SearchState(heroes: [makeSuperHero()]))
        #expect(SearchState(heroes: [makeSuperHero(id: "1")]) != SearchState(heroes: [makeSuperHero(id: "2")]))
    }
}
