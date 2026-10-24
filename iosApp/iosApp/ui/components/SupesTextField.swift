
import SwiftUI
import Shared

struct SupesTextField: View {

    struct Style {

        var cornerRadius: CGFloat = 8
        var contentPadding: CGFloat = 12
        var verticalSpacing: CGFloat = 4
        var borderWidth: CGFloat = 1
        var backgroundColor: Color = Color(.systemGray6)
        var borderColor: Color = Color(.separator)
        var focusedBorderColor: Color = .accentColor
        var errorColor: Color = .red
        // `.secondary` narrowly fails the 4.5:1 contrast audit on light backgrounds.
        var labelColor: Color = .primary.opacity(0.8)
        var labelFont: Font = SupesTypography().labelMedium
        var textFont: Font = SupesTypography().bodyLarge
        var errorFont: Font = SupesTypography().labelMedium
        var disabledOpacity: Double = 0.5
        var clearButtonLabel: String = I18nUtil().getClearButtonLabel().localized()

        // Fonts come from SupesTypography, which builds Noto Sans through `SupesFont`
        // and therefore scales with Dynamic Type (TTFs are registered at app launch).

        static let `default` = Style()

        static let search = Style(
            cornerRadius: 8,
            backgroundColor: .clear,
            borderColor: .black
        )
    }

    /// Single source of truth for every accessibility identifier this component
    /// publishes. Derived names are computed, never concatenated at call sites, so
    /// renaming the scheme updates the app and the tests together.
    struct Identifiers: Equatable {

        let field: String

        init(_ field: String) {
            self.field = field
        }

        var label: String { field + ".label" }
        var error: String { field + ".error" }
        var clearButton: String { field + ".clear" }
        var trailingButton: String { field + ".trailing" }
    }

    enum BorderState: Equatable {
        case normal
        case focused
        case error
    }

    enum Logic {

        static func borderState(hasError: Bool, isFocused: Bool) -> BorderState {
            if hasError { return .error }
            if isFocused { return .focused }
            return .normal
        }

        static func enforceMaxLength(_ text: String, maxLength: Int?) -> String {
            guard let maxLength, maxLength >= 0, text.count > maxLength else { return text }
            return String(text.prefix(maxLength))
        }

        static func showsClearButton(
            text: String,
            isSecure: Bool,
            isEnabled: Bool,
            hasTrailingIcon: Bool
        ) -> Bool {
            isEnabled && !isSecure && !hasTrailingIcon && !text.isEmpty
        }

        static func accessibilityLabel(label: String?, placeholder: String) -> String {
            if let label, !label.isEmpty { return label }
            return placeholder
        }
    }

    var label: String? = nil
    var placeholder: String
    @Binding var text: String
    var errorMessage: String? = nil
    var isSecure: Bool = false
    var isEnabled: Bool = true
    var isLoading: Bool = false
    var keyboardType: UIKeyboardType = .default
    var textContentType: UITextContentType? = nil
    var autocapitalization: TextInputAutocapitalization = .sentences
    var submitLabel: SubmitLabel = .return
    var axis: Axis = .horizontal
    var leadingIcon: String? = nil
    var trailingIcon: String? = nil
    var trailingIconLabel: String? = nil
    var trailingAction: () -> Void = {}
    var maxLength: Int? = nil
    var identifiers: Identifiers? = nil
    var style: Style = .default
    var onSubmit: () -> Void = {}

    @FocusState private var isFocused: Bool

    private var isInteractive: Bool { isEnabled && !isLoading }

    private var borderColor: Color {
        switch Logic.borderState(hasError: errorMessage != nil, isFocused: isFocused) {
        case .error: return style.errorColor
        case .focused: return style.focusedBorderColor
        case .normal: return style.borderColor
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: style.verticalSpacing) {
            if let label {
                Text(label)
                    .font(style.labelFont)
                    .foregroundStyle(style.labelColor)
                    .accessibilityIdentifier(identifiers?.label)
            }

            HStack(spacing: 8) {
                if let leadingIcon {
                    Image(systemName: leadingIcon)
                        .foregroundStyle(.secondary)
                        .accessibilityHidden(true)
                }

                field
                    .font(style.textFont)
                    .focused($isFocused)
                    .disabled(!isInteractive)
                    .onSubmit(onSubmit)
                    .accessibilityIdentifier(identifiers?.field)
                    .accessibilityLabel(
                        Logic.accessibilityLabel(label: label, placeholder: placeholder)
                    )

                trailingAccessory
            }
            .padding(style.contentPadding)
            .background(style.backgroundColor)
            .clipShape(RoundedRectangle(cornerRadius: style.cornerRadius))
            .overlay(
                RoundedRectangle(cornerRadius: style.cornerRadius)
                    .stroke(borderColor, lineWidth: style.borderWidth)
            )
            .opacity(isInteractive ? 1 : style.disabledOpacity)
            .animation(.easeInOut(duration: 0.15), value: isFocused)

            if let errorMessage {
                Text(errorMessage)
                    .font(style.errorFont)
                    .foregroundStyle(style.errorColor)
                    .padding(.horizontal, 4)
                    .transition(.opacity)
                    .accessibilityIdentifier(identifiers?.error)
                    .onAppear { AccessibilityNotification.Announcement(errorMessage).post() }
            }
        }
        .animation(.easeInOut(duration: 0.2), value: errorMessage)
        .onChange(of: text) { _, newValue in
            let enforced = Logic.enforceMaxLength(newValue, maxLength: maxLength)
            if enforced != newValue { text = enforced }
        }
    }

    @ViewBuilder
    private var field: some View {
        if isSecure {
            SecureField(placeholder, text: $text)
                .textContentType(textContentType)
                .submitLabel(submitLabel)
        } else {
            TextField(placeholder, text: $text, axis: axis)
                .keyboardType(keyboardType)
                .textContentType(textContentType)
                .textInputAutocapitalization(autocapitalization)
                .submitLabel(submitLabel)
        }
    }

    @ViewBuilder
    private var trailingAccessory: some View {
        if let trailingIcon {
            Button(action: trailingAction) {
                Image(systemName: trailingIcon)
                    .foregroundStyle(.secondary)
                    .accessibilityHidden(true)
            }
            .buttonStyle(.plain)
            .disabled(!isInteractive)
            .accessibilityIdentifier(identifiers?.trailingButton)
            .accessibilityLabel(trailingIconLabel ?? trailingIcon)
        } else if Logic.showsClearButton(
            text: text,
            isSecure: isSecure,
            isEnabled: isInteractive,
            hasTrailingIcon: false
        ) {
            Button {
                text = ""
            } label: {
                Image(systemName: "xmark.circle.fill")
                    .foregroundStyle(.secondary)
                    .accessibilityHidden(true)
            }
            .buttonStyle(.plain)
            .accessibilityIdentifier(identifiers?.clearButton)
            .accessibilityLabel(style.clearButtonLabel)
        }
    }
}

#Preview("States") {
    VStack(alignment: .leading, spacing: 24) {
        SupesTextField(label: "Name", placeholder: "Enter a name", text: .constant(""))
        SupesTextField(
            placeholder: "With error",
            text: .constant("xx"),
            errorMessage: "Must be at least 3 characters"
        )
        SupesTextField(placeholder: "Disabled", text: .constant("Read only"), isEnabled: false)
        SupesTextField(placeholder: "Password", text: .constant("secret"), isSecure: true)
    }
    .padding()
}
