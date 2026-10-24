import Testing
@testable import supes

@Suite("SearchIntent")
struct SearchIntentTests {

    @Test("Cases with equal payloads are equal")
    func payloadEquality() {
        #expect(SearchIntent.queryChanged("batman") == .queryChanged("batman"))
        #expect(SearchIntent.heroSelected("1") == .heroSelected("1"))
        #expect(SearchIntent.searchSubmitted == .searchSubmitted)
    }

    @Test("Payloads participate in equality")
    func payloadDifferences() {
        #expect(SearchIntent.queryChanged("batman") != .queryChanged("superman"))
        #expect(SearchIntent.heroSelected("1") != .heroSelected("2"))
    }

    @Test("Different cases are never equal")
    func caseDifferences() {
        #expect(SearchIntent.queryChanged("") != .searchSubmitted)
        #expect(SearchIntent.searchSubmitted != .heroSelected(""))
        #expect(SearchIntent.heroSelected("batman") != .queryChanged("batman"))
    }
}
