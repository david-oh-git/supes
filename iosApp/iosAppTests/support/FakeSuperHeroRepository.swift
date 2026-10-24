import Foundation
import Shared

final class FakeSuperHeroRepository: NSObject, SuperHeroRepository {

    var searchResult: SupesResult<NSArray>? = successResult([])
    var searchError: Error?

    private(set) var receivedQueries: [String] = []
    private(set) var savedHeroes: [SuperHero] = []
    private(set) var deletedHeroes: [SuperHero] = []

    func search(
        query: String,
        completionHandler: @escaping (SupesResult<NSArray>?, Error?) -> Void
    ) {
        receivedQueries.append(query)
        completionHandler(searchResult, searchError)
    }

    func save(superHero: SuperHero, completionHandler: @escaping (Error?) -> Void) {
        savedHeroes.append(superHero)
        completionHandler(nil)
    }

    func delete(superHero: SuperHero, completionHandler: @escaping (Error?) -> Void) {
        deletedHeroes.append(superHero)
        completionHandler(nil)
    }
}
