
import SwiftUI
import Shared

@main
struct iOSApp: App {

    init() {
        SupesFont.register()
        KoinHelperKt.doInitKoinIfNeeded()
        NapierHelperKt.doInitNapier()
    }


    var body: some Scene {
        WindowGroup {
            rootView
        }
    }

    @ViewBuilder
    private var rootView: some View {
        #if DEBUG
        if ProcessInfo.processInfo.arguments.contains("-uiTestHarness") {
            SupesTextFieldHarnessView()
        } else {
            SupesMainView()
        }
        #else
        SupesMainView()
        #endif
    }
}


