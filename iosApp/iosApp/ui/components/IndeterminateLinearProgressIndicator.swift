//
//  IndeterminateLinearProgressIndicator.swift
//  iosApp
//
//  Created by shinji on 5/4/26.
//

import SwiftUI

struct IndeterminateLinearProgressIndicator: View {

    var style: LinearProgressIndicatorStyle = .default

    @State private var isAnimating = false

    var body: some View {
        GeometryReader { geometry in
            let width = geometry.size.width

            ZStack(alignment: .leading) {
                // track
                fullTrack(width: width)
                    .foregroundStyle(style.trackColor)

                // leading bar — shorter, travels faster
                travellingBar(barWidth: width * 0.4)
                    .foregroundStyle(style.indicatorColor)
                    .offset(x: isAnimating ? width : -width * 0.4)

                // trailing bar — longer, travels slower
                travellingBar(barWidth: width * 0.7)
                    .foregroundStyle(style.indicatorColor.opacity(0.6))
                    .offset(x: isAnimating ? width : -width * 0.7)
            }
            .clipped()
        }
        .frame(height: style.trackHeight)
        .onAppear {
            withAnimation(
                .linear(duration: 1.6)
                .repeatForever(autoreverses: false)
            ) {
                isAnimating = true
            }
        }
        .onDisappear {
            isAnimating = false
        }
        .accessibilityLabel(Text("Loading"))
    }

    @ViewBuilder
    private func fullTrack(width: CGFloat) -> some View {
        switch style.strokeCap {
        case .butt:
            Rectangle()
                .frame(width: width, height: style.trackHeight)
        case .round:
            RoundedRectangle(cornerRadius: style.trackHeight / 2)
                .frame(width: width, height: style.trackHeight)
        }
    }

    @ViewBuilder
    private func travellingBar(barWidth: CGFloat) -> some View {
        switch style.strokeCap {
        case .butt:
            Rectangle()
                .frame(width: barWidth, height: style.trackHeight)
        case .round:
            RoundedRectangle(cornerRadius: style.trackHeight / 2)
                .frame(width: barWidth, height: style.trackHeight)
        }
    }
}

#Preview {
    IndeterminateLinearProgressIndicator()
}
