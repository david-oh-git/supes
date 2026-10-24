//
//  MaterialStyleIndeterminateBar.swift
//  iosApp
//
//  Created by shinji on 8/21/26.
//

import SwiftUI

struct IndeterminateBar: View {
    @State private var animateFirst = false
    @State private var animateSecond = false

    var trackColor: Color = Color.gray.opacity(0.2)
    var barColor: Color = .blue
    var height: CGFloat = 4

    var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .leading) {
                Capsule().fill(trackColor)

                Capsule()
                    .fill(barColor)
                    .frame(width: geometry.size.width * 0.5)
                    .offset(x: animateFirst ? geometry.size.width : -geometry.size.width * 0.3)

                Capsule()
                    .fill(barColor.opacity(0.7))
                    .frame(width: geometry.size.width * 0.2)
                    .offset(x: animateSecond ? geometry.size.width : -geometry.size.width * 0.2)
            }
        }
        .frame(height: height)
        .clipShape(Capsule())
        .onAppear {
            withAnimation(.linear(duration: 1.6).repeatForever(autoreverses: false)) {
                animateFirst = true
            }
            withAnimation(.linear(duration: 1.9).repeatForever(autoreverses: false).delay(1.5)) {
                animateSecond = true
            }
        }
        .onDisappear{
            animateFirst = false
            animateSecond = false
        }
    }
}
