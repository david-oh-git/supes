
import Combine
import Shared
import Testing
@testable import supes

@Suite("SearchViewModel")
@MainActor
struct SearchViewModelTests {

    @Test("Query changes update the state without searching")
    func queryChanged() {
        let repository = FakeSuperHeroRepository()
        let viewModel = SearchViewModel(superHeroRepository: repository)

        viewModel.onIntent(.queryChanged("batman"))

        #expect(viewModel.state.query == "batman")
        #expect(viewModel.state.queryError == false)
        #expect(viewModel.state.isLoading == false)
        #expect(repository.receivedQueries.isEmpty)
    }

    @Test("Query changes clear a previous validation error")
    func queryChangedClearsError() {
        let viewModel = SearchViewModel(superHeroRepository: FakeSuperHeroRepository())

        viewModel.onIntent(.searchSubmitted)
        #expect(viewModel.state.queryError)

        viewModel.onIntent(.queryChanged("b"))

        #expect(viewModel.state.queryError == false)
    }

    @Test("Blank queries surface the error without calling the repository", arguments: ["", " ", "  \n\t "])
    func submitBlankQuery(query: String) {
        let repository = FakeSuperHeroRepository()
        let viewModel = SearchViewModel(superHeroRepository: repository)

        viewModel.onIntent(.queryChanged(query))
        viewModel.onIntent(.searchSubmitted)

        #expect(viewModel.state.queryError)
        #expect(viewModel.state.isLoading == false)
        #expect(repository.receivedQueries.isEmpty)
    }

    @Test("Successful search publishes the heroes and stops loading")
    func searchSuccess() async throws {
        let repository = FakeSuperHeroRepository()
        let heroes = [makeSuperHero(id: "1", name: "Batman"), makeSuperHero(id: "2", name: "Superman")]
        repository.searchResult = successResult(heroes)

        let viewModel = SearchViewModel(superHeroRepository: repository)
        let effects = EffectRecorder(publisher: viewModel.effect.eraseToAnyPublisher())

        let expectedQuery = "batman"
        viewModel.onIntent(.queryChanged(expectedQuery))
        viewModel.onIntent(.searchSubmitted)

        #expect(viewModel.state.isLoading)

        try await waitUntil { !viewModel.state.isLoading }

        #expect(repository.receivedQueries == [expectedQuery])
        #expect(viewModel.state.heroes == heroes)
        #expect(effects.values.isEmpty)
    }

    @Test("The repository receives the query as entered")
    func searchSendsRawQuery() async throws {
        let repository = FakeSuperHeroRepository()
        let viewModel = SearchViewModel(superHeroRepository: repository)

        viewModel.onIntent(.queryChanged("  batman  "))
        viewModel.onIntent(.searchSubmitted)

        try await waitUntil { !viewModel.state.isLoading }

        #expect(repository.receivedQueries == ["  batman  "])
    }

    @Test("Failure emits the error effect and keeps the previous heroes")
    func searchFailure() async throws {
        let repository = FakeSuperHeroRepository()
        let hero = makeSuperHero()
        repository.searchResult = successResult([hero])

        let viewModel = SearchViewModel(superHeroRepository: repository)
        let effects = EffectRecorder(publisher: viewModel.effect.eraseToAnyPublisher())

        viewModel.onIntent(.queryChanged("batman"))
        viewModel.onIntent(.searchSubmitted)
        try await waitUntil { !viewModel.state.isLoading }

        repository.searchResult = failureResult(SupesErrorUnauthorized())
        viewModel.onIntent(.searchSubmitted)
        try await waitUntil { !effects.values.isEmpty }

        #expect(viewModel.state.heroes == [hero])
        #expect(viewModel.state.isLoading == false)

        guard case let .showError(error) = effects.values.first else {
            Issue.record("Expected showError")
            return
        }
        #expect(error is SupesErrorUnauthorized)
    }

    @Test("A missing result emits an invalid response effect")
    func searchWithoutResult() async throws {
        let repository = FakeSuperHeroRepository()
        repository.searchResult = nil

        let viewModel = SearchViewModel(superHeroRepository: repository)
        let effects = EffectRecorder(publisher: viewModel.effect.eraseToAnyPublisher())

        viewModel.onIntent(.queryChanged("batman"))
        viewModel.onIntent(.searchSubmitted)

        try await waitUntil { !effects.values.isEmpty && !viewModel.state.isLoading }

        #expect(viewModel.state.heroes.isEmpty)
        #expect(viewModel.state.isLoading == false)

        guard case let .showError(error) = effects.values.first else {
            Issue.record("Expected showError")
            return
        }
        #expect(error is SupesErrorInvalidResponse)
    }

    @Test("Selecting a hero emits navigation without searching")
    func heroSelected() {
        let repository = FakeSuperHeroRepository()
        let viewModel = SearchViewModel(superHeroRepository: repository)
        let effects = EffectRecorder(publisher: viewModel.effect.eraseToAnyPublisher())
        let initial = viewModel.state

        viewModel.onIntent(.heroSelected("42"))

        guard case let .navigateToHero(id) = effects.values.first else {
            Issue.record("Expected navigateToHero")
            return
        }
        #expect(id == "42")
        #expect(viewModel.state == initial)
        #expect(repository.receivedQueries.isEmpty)
    }

    @Test("A second search replaces the previous results")
    func searchReplacesPreviousResults() async throws {
        let repository = FakeSuperHeroRepository()
        let batman = makeSuperHero(id: "1", name: "Batman")
        let superman = makeSuperHero(id: "2", name: "Superman")

        repository.searchResult = successResult([batman])
        let viewModel = SearchViewModel(superHeroRepository: repository)

        viewModel.onIntent(.queryChanged("batman"))
        viewModel.onIntent(.searchSubmitted)
        try await waitUntil { !viewModel.state.isLoading }
        #expect(viewModel.state.heroes == [batman])

        repository.searchResult = successResult([superman])
        viewModel.onIntent(.queryChanged("superman"))
        viewModel.onIntent(.searchSubmitted)
        try await waitUntil { viewModel.state.heroes == [superman] }

        #expect(viewModel.state.isLoading == false)
        #expect(repository.receivedQueries == ["batman", "superman"])
    }
}
