

import Foundation
import Shared

enum SearchReducer {
    
    static func reduce(state: SearchState, intent: SearchIntent) -> SearchState {
        var state = state
        
        switch intent {
        case let .queryChanged(query):
            state.query = query
            state.queryError = false
            
        case .searchSubmitted:
            if state.query.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                state.queryError = true
            } else {
                state.isLoading = true
                state.queryError = false
            }
            
        case .heroSelected:
            break
        }
        
        return state
    }
    
    static func reduce(state: SearchState, result: SupesResult<NSArray>?) -> SearchState {
        var state = state
        
        switch result {
        case let success as SupesResultSuccess<NSArray>:
            state.heroes = (success.data as? [SuperHero]) ?? []
            state.isLoading = false
        case _ where result?.isFailure != nil:
            state.isLoading = false
        default:
            state.isLoading = false
        }
        
        return state
    }
    
}
