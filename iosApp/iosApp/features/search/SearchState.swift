

import Foundation
import Shared

struct SearchState: Equatable {

    var query: String = ""
    var queryError: Bool = false
    var isLoading: Bool = false
    var heroes: [SuperHero] = []
}
