import Testing
import UIKit

/// Tests run inside the app, so the app must have launched before this check.
@MainActor
@Test func appLaunchesWithScene() {
    #expect(!UIApplication.shared.connectedScenes.isEmpty)
}
