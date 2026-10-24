
import CoreText
import SwiftUI

// Fonts are registered with CoreText at first use (and explicitly at launch), then
// built with `Font.custom(_:size:relativeTo:)` so they scale with Dynamic Type.
// The names are the PostScript names of the TTFs shipped inside `supes:shared.bundle`.
enum SupesFont {

    private struct FontFace {
        let resource: String
        let postScriptName: String
    }

    private static let regularFace = FontFace(
        resource: "notosans_var_font",
        postScriptName: "NotoSans-Regular"
    )
    private static let italicFace = FontFace(
        resource: "notosans_italic_var_font",
        postScriptName: "NotoSans-Italic"
    )
    private static let faces = [regularFace, italicFace]

    private static var isRegistered = false

    static func register() {
        guard !isRegistered else { return }
        isRegistered = true

        for face in faces {
            guard let url = fontFileURL(named: face.resource) else {
                print("SupesFont: could not find \(face.resource).ttf in supes:shared.bundle")
                continue
            }

            var error: Unmanaged<CFError>?
            if !CTFontManagerRegisterFontsForURL(url as CFURL, .process, &error),
               let error {
                print("SupesFont: failed to register \(face.resource).ttf: \(error.takeRetainedValue())")
            }
        }
    }

    static func regular(_ size: CGFloat) -> Font {
        register()
        return .custom(regularFace.postScriptName, size: size, relativeTo: .body)
    }

    static func medium(_ size: CGFloat) -> Font {
        register()
        return .custom(regularFace.postScriptName, size: size, relativeTo: .body).weight(.medium)
    }

    static func bold(_ size: CGFloat) -> Font {
        register()
        return .custom(regularFace.postScriptName, size: size, relativeTo: .body).weight(.bold)
    }

    static func italic(_ size: CGFloat) -> Font {
        register()
        return .custom(italicFace.postScriptName, size: size, relativeTo: .body)
    }

    private static func fontFileURL(named name: String) -> URL? {
        guard let bundleURL = sharedBundleURL else { return nil }

        if let url = Bundle(url: bundleURL)?.url(forResource: name, withExtension: "ttf") {
            return url
        }

        let candidates = [
            bundleURL.appendingPathComponent("Contents/Resources").appendingPathComponent("\(name).ttf"),
            bundleURL.appendingPathComponent("\(name).ttf")
        ]
        return candidates.first { FileManager.default.fileExists(atPath: $0.path) }
    }

    private static var sharedBundleURL: URL? {
        let bundled = Bundle.main.bundleURL.appendingPathComponent("supes:shared.bundle")
        if FileManager.default.fileExists(atPath: bundled.path) {
            return bundled
        }
        return Bundle.main.url(forResource: "supes:shared", withExtension: "bundle")
    }
}
