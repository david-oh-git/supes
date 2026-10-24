//
//  LinearProgressIndicator.swift
//  iosApp
//
//  Created by shinji on 5/4/26.
//

import SwiftUI

struct LinearProgressIndicator: View {
    
    let progress: Double          // 0.0 to 1.0
    var style: LinearProgressIndicatorStyle = .default
    
    @State private var animatedProgress: Double = 0
    
    var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .leading) {
                // Track
                trackShape(width: geometry.size.width)
                    .foregroundStyle(style.trackColor)
                // Progress indicator
                trackShape(width: geometry.size.width * max(0, min(1, animatedProgress)))
                    .foregroundStyle(style.indicatorColor)
            }
        }
        .onAppear {
            withAnimation(.easeInOut(duration: 0.3)) {
                animatedProgress = progress
            }
        }.accessibilityValue(Text("\(Int(progress * 100)) percent"))
            .accessibilityLabel(Text("Progress indicator"))
    }
    
    @ViewBuilder
    private func trackShape(width: CGFloat) -> some View {
        switch style.strokeCap {
        case .butt:
            Rectangle()
                .frame(width: max(0, width), height: style.trackHeight)
        case .round:
            RoundedRectangle(cornerRadius: style.trackHeight / 2)
                .frame(width: max(0, width), height: style.trackHeight)
        }
    }
}

#Preview {
    LinearProgressIndicator(progress: 0.75)
}
