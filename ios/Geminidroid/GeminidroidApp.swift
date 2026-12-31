import SwiftUI

@main
struct GeminidroidApp: App {
    @StateObject private var store = ReceiverStore()

    var body: some Scene {
        WindowGroup {
            ReceiverListView()
                .environmentObject(store)
                .tint(.orange)
        }
    }
}
