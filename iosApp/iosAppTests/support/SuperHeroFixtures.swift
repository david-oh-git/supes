import Foundation
import Shared

func makeSuperHero(
    id: String = "1",
    name: String = "Batman",
    groupAffiliation: String? = nil
) -> SuperHero {
    SuperHero(
        id: id,
        name: name,
        powerStats: nil,
        biography: nil,
        appearance: nil,
        work: nil,
        connections: groupAffiliation.map { Connections(groupAffiliation: $0, relatives: nil) },
        image: nil
    )
}
