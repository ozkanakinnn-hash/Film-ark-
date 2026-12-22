import XCTest

/// Gerçek iOS derlemesinde baştan sona akış: karşılama, makarayı çevirme, karar, sekmeler.
final class FlowTests: XCTestCase {
  private let app = XCUIApplication()

  private func find(_ tag: String, _ wait: TimeInterval = 40) -> XCUIElement {
    let e = app.descendants(matching: .any).matching(identifier: tag).firstMatch
    XCTAssertTrue(e.waitForExistence(timeout: wait), "\(tag) görünmedi")
    return e
  }

  private func shot(_ name: String) {
    Thread.sleep(forTimeInterval: 3)
    let dir = URL(fileURLWithPath: "/tmp/makara-ios")
    try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
    try? XCUIScreen.main.screenshot().pngRepresentation.write(to: dir.appendingPathComponent("\(name).png"))
  }

  func testDecisionFlow() {
    continueAfterFailure = false
    app.launch()
    _ = find("onboarding_0", 120)
    shot("1-karsilama")
    for _ in 0..<3 { find("onboarding_next").tap(); Thread.sleep(forTimeInterval: 1) }
    _ = find("spin")
    shot("2-makara")
    find("spin").tap()
    _ = find("result_title")
    shot("3-sonuc")
    find("result_accept").tap()
    find("result_close").tap()
    find("tab_discover").tap()
    _ = find("open_search")
    shot("4-kesfet")
    find("tab_together").tap()
    find("mode_duel").tap()
    _ = find("duel_0")
    shot("5-duello")
    find("back").tap()
    find("tab_journal").tap()
    find("journal_decisions").tap()
    shot("6-defter")
    XCTAssertEqual(app.state, .runningForeground)
  }
}
