

import Combine
import Foundation
import Shared

@MainActor
final class SearchViewModel: ObservableObject {
    
    private let superHeroRepository: SuperHeroRepository
    
    @Published
    private(set) var state: SearchState = SearchState()
    
    let effect = PassthroughSubject<SearchEffect, Never>()
    
    private var searchTask: Task<Void, Never>? = nil
    
    init(
        superHeroRepository: SuperHeroRepository = KoinHelper().superHeroRepository()
    ) {
        self.superHeroRepository = superHeroRepository
    }
    
    deinit {
        searchTask?.cancel()
    }
    
    func onIntent(_ intent: SearchIntent) {
        state = SearchReducer.reduce(state: state, intent: intent)
        
        switch intent {
        case .queryChanged:
            break
            
        case let .heroSelected(id):
            effect.send(.navigateToHero(id: id))
            
        case .searchSubmitted:
            search()
        }
    }
    
    private func search() {
        let query = state.query
        if query.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty { return }
        
        let repository = superHeroRepository
        searchTask?.cancel()
        searchTask = Task { [weak self] in
            let result = await repositorySearch(repository, query: query)
            guard let self, !Task.isCancelled else { return }
            
            if let result {
                self.state = SearchReducer.reduce(state: self.state, result: result)
                
                if let failure = result.error(), result.isFailure {
                    self.effect.send(.showError(error: failure))
                }
            } else {
                self.state = SearchReducer.reduce(state: self.state, result: result)
                self.effect.send(.showError(error: SupesErrorInvalidResponse()))
            }
        }
    }
}

private func repositorySearch(
    _ repository: SuperHeroRepository,
    query: String
) async -> SupesResult<NSArray>? {
    await withCheckedContinuation { continuation in
        repository.search(query: query) { result, error in
            if let error {
                LoggerKt.logError(
                    message: "repositorySearch failed: \(error.localizedDescription)",
                    tag: "NETWORK_TAG"
                )
            }
            continuation.resume(returning: result)
        }
    }
}
