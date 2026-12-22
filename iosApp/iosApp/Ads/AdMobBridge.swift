// Yalnızca project.ads.yml ile üretilen projede derlenir; reklamsız yayında SDK da bu kod da yoktur.
#if canImport(GoogleMobileAds)
  import GoogleMobileAds
  import Shared
  import UIKit
  import UserMessagingPlatform

  final class AdMobBridge: NSObject, IosAdBridge, FullScreenContentDelegate {
    private var started = false
    private var ready = false
    private var interstitial: InterstitialAd?
    private var waiting: [() -> Void] = []

    private func id(_ key: String) -> String { Bundle.main.object(forInfoDictionaryKey: key) as? String ?? "" }
    private var top: UIViewController? {
      var c = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.flatMap(\.windows).first(where: \.isKeyWindow)?.rootViewController
      while let next = c?.presentedViewController { c = next }
      return c
    }

    /// Onay alınmadan hiçbir reklam isteği yapılmaz.
    func start() {
      guard !started else { return }
      started = true
      ConsentInformation.shared.requestConsentInfoUpdate(with: RequestParameters()) { [weak self] _ in
        guard let self, let top = self.top else { return }
        ConsentForm.loadAndPresentIfRequired(from: top) { _ in self.begin() }
      }
    }

    private func begin() {
      guard ConsentInformation.shared.canRequestAds, !ready else { return }
      MobileAds.shared.requestConfiguration.maxAdContentRating = .teen
      MobileAds.shared.start { [weak self] _ in
        DispatchQueue.main.async {
          guard let self else { return }
          self.ready = true
          self.waiting.forEach { $0() }
          self.waiting = []
          self.loadInterstitial()
        }
      }
    }

    private func whenReady(_ work: @escaping () -> Void) { if ready { work() } else { waiting.append(work) } }

    func bannerView() -> UIView {
      let banner = BannerView(adSize: currentOrientationAnchoredAdaptiveBanner(width: UIScreen.main.bounds.width))
      banner.adUnitID = id("AdBannerID")
      banner.rootViewController = top
      whenReady { [weak banner] in banner?.load(Request()) }
      return banner
    }

    func nativeView() -> UIView {
      let slot = NativeSlot(unit: id("AdNativeID"), root: top)
      whenReady { [weak slot] in slot?.load() }
      return slot
    }

    private func loadInterstitial() {
      InterstitialAd.load(with: id("AdInterstitialID"), request: Request()) { [weak self] ad, _ in
        ad?.fullScreenContentDelegate = self
        self?.interstitial = ad
      }
    }

    func showInterstitial() -> Bool {
      guard let ad = interstitial, let top else { return false }
      interstitial = nil
      ad.present(from: top)
      return true
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) { loadInterstitial() }

    func privacyOptionsRequired() -> Bool { ConsentInformation.shared.privacyOptionsRequirementStatus == .required }
    func showPrivacyOptions() { if let top { ConsentForm.presentPrivacyOptionsForm(from: top) { _ in } } }
  }

  /// Yerel reklam kartı; "Reklam" etiketi her zaman görünür.
  private final class NativeSlot: UIView, NativeAdLoaderDelegate {
    private let loader: AdLoader

    init(unit: String, root: UIViewController?) {
      loader = AdLoader(adUnitID: unit, rootViewController: root, adTypes: [.native], options: nil)
      super.init(frame: .zero)
      loader.delegate = self
    }
    required init?(coder: NSCoder) { fatalError("kullanılmıyor") }
    func load() { loader.load(Request()) }

    func adLoader(_ adLoader: AdLoader, didFailToReceiveAdWithError error: Error) {}
    func adLoader(_ adLoader: AdLoader, didReceive ad: NativeAd) {
      subviews.forEach { $0.removeFromSuperview() }
      let view = NativeAdView()
      let tag = UILabel(), title = UILabel(), body = UILabel(), media = MediaView(), action = UILabel()
      tag.text = Locale.preferredLanguages.first?.hasPrefix("tr") == true ? "Reklam" : "Ad"
      tag.font = .systemFont(ofSize: 12, weight: .bold)
      tag.textColor = .secondaryLabel
      title.text = ad.headline
      title.font = .systemFont(ofSize: 16, weight: .bold)
      body.text = ad.body
      body.font = .systemFont(ofSize: 14)
      body.numberOfLines = 2
      body.textColor = .secondaryLabel
      action.text = ad.callToAction
      action.font = .systemFont(ofSize: 15, weight: .bold)
      action.textAlignment = .center
      action.backgroundColor = .tertiarySystemFill
      media.mediaContent = ad.mediaContent
      let stack = UIStackView(arrangedSubviews: [tag, title, media, body, action])
      stack.axis = .vertical
      stack.spacing = 8
      stack.isLayoutMarginsRelativeArrangement = true
      stack.layoutMargins = UIEdgeInsets(top: 12, left: 14, bottom: 14, right: 14)
      view.backgroundColor = .secondarySystemBackground
      view.layer.cornerRadius = 20
      view.clipsToBounds = true
      view.headlineView = title
      view.bodyView = body
      view.mediaView = media
      view.callToActionView = action
      fill(view, in: self)
      fill(stack, in: view)
      action.heightAnchor.constraint(equalToConstant: 44).isActive = true
      view.nativeAd = ad
    }

    private func fill(_ child: UIView, in parent: UIView) {
      child.translatesAutoresizingMaskIntoConstraints = false
      parent.addSubview(child)
      NSLayoutConstraint.activate([
        child.topAnchor.constraint(equalTo: parent.topAnchor), child.bottomAnchor.constraint(equalTo: parent.bottomAnchor),
        child.leadingAnchor.constraint(equalTo: parent.leadingAnchor), child.trailingAnchor.constraint(equalTo: parent.trailingAnchor),
      ])
    }
  }
#endif
