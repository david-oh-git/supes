#if DEBUG
import SwiftUI

struct SupesTextFieldHarnessView: View {

    @State private var text = ""
    @State private var error: String?
    @State private var isDisabled = false
    @State private var isSecure = false

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            SupesTextField(
                label: "Search",
                placeholder: "Search heroes",
                text: $text,
                errorMessage: error,
                isSecure: isSecure,
                isEnabled: !isDisabled,
                identifiers: .init("harness.field")
            )

            Button("Toggle error") {
                error = error == nil ? "Invalid input" : nil
            }
            .accessibilityIdentifier("harness.toggleError")

            Button("Toggle disabled") {
                isDisabled.toggle()
            }
            .accessibilityIdentifier("harness.toggleDisabled")

            Button("Toggle secure") {
                isSecure.toggle()
            }
            .accessibilityIdentifier("harness.toggleSecure")
        }
        .padding()
    }
}
#endif
