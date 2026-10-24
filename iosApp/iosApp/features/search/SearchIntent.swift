

import Foundation

enum SearchIntent: Equatable {

    case queryChanged(String)

    case searchSubmitted

    case heroSelected(String)
}
