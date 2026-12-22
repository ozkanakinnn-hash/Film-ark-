import Shared
import SwiftUI

@main
struct MakaraIOSApp: App {
  var body: some Scene {
    WindowGroup { ComposeRoot().ignoresSafeArea() }
  }
}

private struct ComposeRoot: UIViewControllerRepresentable {
  func makeUIViewController(context: Context) -> UIViewController {
    #if canImport(GoogleMobileAds)
      return MainViewControllerKt.MainViewController(ads: AdMobBridge())
    #else
      return MainViewControllerKt.MainViewController(ads: nil)
    #endif
  }
  func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
