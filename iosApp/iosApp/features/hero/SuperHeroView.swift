

import SwiftUI
import Shared

struct SuperHeroView: View {

    let heroId: String

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(heroId)
                .titleMediumStyle()
        }
        .padding(16)
        .navigationTitle(heroId)
    } // END body

} // END HeroDetailView

#Preview {
    SuperHeroView(heroId: "1")
}
