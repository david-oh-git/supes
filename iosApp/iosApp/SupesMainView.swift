
import Shared
import SwiftUI

struct SupesMainView: View {
    
    @State private var path = [String]()
    
    var body: some View {
        
        NavigationStack(path: $path) {
            SearchView(
                path: $path
            ).navigationDestination(for: String.self) { heroId in
                SuperHeroView(heroId: heroId)
            }
        }
        
    }
}

struct SupesMainView_Previews: PreviewProvider {
    static var previews: some View {
        KoinPreview {
            SupesMainView()
        }
    }
}
