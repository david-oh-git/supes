

import SwiftUI

struct SupesSpacer: View {
    
    var width: CGFloat? = nil
    var height: CGFloat? = nil
    
    
    var body: some View {
        Spacer().frame(width: width, height: height)
    }
}


