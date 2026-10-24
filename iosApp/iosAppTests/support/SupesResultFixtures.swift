import Foundation
import Shared

func successResult(_ heroes: [SuperHero]) -> SupesResult<NSArray> {
    SupesResultSuccess<NSArray>(data: heroes as NSArray)
}

func failureResult(_ error: any SupesError) -> SupesResult<NSArray> {
    unsafeBitCast(SupesResultFailure(error: error), to: SupesResult<NSArray>.self)
}
