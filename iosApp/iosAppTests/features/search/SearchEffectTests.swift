import Shared
import Testing
@testable import supes

@Suite("SearchEffect")
struct SearchEffectTests {

    @Test("Navigation carries the selected hero id")
    func navigateToHero() {
        let expectedId = "7"
        guard case let .navigateToHero(id) = SearchEffect.navigateToHero(id: expectedId) else {
            Issue.record("Expected navigateToHero")
            return
        }

        #expect(id == expectedId)
    }

    @Test("Errors are carried through unchanged")
    func showError() {
        let expectError = SupesErrorNetwork()
        guard case let .showError(carried) = SearchEffect.showError(error: expectError) else {
            Issue.record("Expected showError")
            return
        }

        #expect(carried is SupesErrorNetwork)
    }

    @Test("Each SupesError variant can be carried")
    func errorVariants() {
        #expect(carriedError(.showError(error: SupesErrorNotFound())) is SupesErrorNotFound)
        #expect(carriedError(.showError(error: SupesErrorNetwork())) is SupesErrorNetwork)
        #expect(carriedError(.showError(error: SupesErrorUnauthorized())) is SupesErrorUnauthorized)
        #expect(carriedError(.showError(error: SupesErrorInvalidResponse())) is SupesErrorInvalidResponse)
        #expect(
            carriedError(.showError(error: SupesErrorUnexpected(cause: KotlinThrowable(message: "boom"))))
                is SupesErrorUnexpected
        )
    }

    private func carriedError(_ effect: SearchEffect) -> (any SupesError)? {
        guard case let .showError(error) = effect else { return nil }
        return error
    }
}
