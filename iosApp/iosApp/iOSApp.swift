
import SwiftUI
import Shared

@main
struct iOSApp: App {

    init() {
        loadMokoResourcesBundle()
    }


    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

private func loadMokoResourcesBundle() {
    let mainBundle = Bundle.main

    print("Main bundle path: \(mainBundle.bundlePath)")

    // recursively list everything in the app bundle
    let fileManager = FileManager.default
    if let enumerator = fileManager.enumerator(atPath: mainBundle.bundlePath) {
        print("Full app bundle contents:")
        while let file = enumerator.nextObject() as? String {
            print("  → \(file)")
        }
    }
}
