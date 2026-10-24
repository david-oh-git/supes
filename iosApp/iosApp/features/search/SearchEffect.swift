

import Foundation
import Shared

enum SearchEffect {

    case navigateToHero(id: String)

    case showError(error: any SupesError)
}
