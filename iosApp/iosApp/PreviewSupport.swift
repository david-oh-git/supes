

import Shared
import SwiftUI

enum PreviewSupport {
    static let startKoin: Void = { KoinHelperKt.doInitKoinIfNeeded() }()
}

struct KoinPreview<Content: View>: View {

    private let content: Content

    init(@ViewBuilder content: () -> Content) {
        _ = PreviewSupport.startKoin
        self.content = content()
    }

    var body: some View {
        content
    }
}
