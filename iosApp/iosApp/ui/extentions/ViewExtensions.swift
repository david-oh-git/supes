

import SwiftUI



extension View {

    /// Applies an accessibility identifier only when one is supplied, so components
    /// can keep identifiers optional without emitting empty-string identifiers.
    @ViewBuilder
    func accessibilityIdentifier(_ identifier: String?) -> some View {
        if let identifier {
            self.accessibilityIdentifier(identifier)
        } else {
            self
        }
    }

    // display
        func displayLargeStyle() -> some View {
            self.font(SupesTypography().displayLarge)
                .tracking(-0.25)
        }

        func displayMediumStyle() -> some View {
            self.font(SupesTypography().displayMedium)
                .tracking(0)
        }

        func displaySmallStyle() -> some View {
            self.font(SupesTypography().displaySmall)
                .tracking(0)
        }

        // headline
        func headlineLargeStyle() -> some View {
            self.font(SupesTypography().headlineLarge)
                .tracking(0)
        }

        func headlineMediumStyle() -> some View {
            self.font(SupesTypography().headlineMedium)
                .tracking(0)
        }

        func headlineSmallStyle() -> some View {
            self.font(SupesTypography().headlineSmall)
                .tracking(0)
        }

        // title
        func titleLargeStyle() -> some View {
            self.font(SupesTypography().titleLarge)
                .tracking(0)
        }

        func titleMediumStyle() -> some View {
            self.font(SupesTypography().titleMedium)
                .tracking(0.15)
        }

        func titleSmallStyle() -> some View {
            self.font(SupesTypography().titleSmall)
                .tracking(0.1)
        }

        // body
        func bodyLargeStyle() -> some View {
            self.font(SupesTypography().bodyLarge)
                .tracking(0.15)
        }

        func bodyMediumStyle() -> some View {
            self.font(SupesTypography().bodyMedium)
                .tracking(0.25)
        }

        func bodySmallStyle() -> some View {
            self.font(SupesTypography().bodySmall)
                .tracking(0.4)
        }

        // label
        func labelLargeStyle() -> some View {
            self.font(SupesTypography().labelLarge)
                .tracking(0.1)
        }

        func labelMediumStyle() -> some View {
            self.font(SupesTypography().labelMedium)
                .tracking(0.5)
        }

        func labelSmallStyle() -> some View {
            self.font(SupesTypography().labelSmall)
                .tracking(0.5)
        }
}
