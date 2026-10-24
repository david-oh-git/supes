

import SwiftUI

struct LinearProgressIndicatorStyle {
    
    var trackColor: Color
    var indicatorColor: Color
    var strokeCap: StrokeCap
    var trackHeight: CGFloat
    
    enum StrokeCap {
        case butt    // square ends — Material3 default
        case round   // rounded ends
    }
    
    static let `default` = LinearProgressIndicatorStyle(
        trackColor: Color(.systemGray5),
        indicatorColor: .primary,
        strokeCap: .round,
        trackHeight: 4
    )
}
