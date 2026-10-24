import XCTest

final class SupesTextFieldUITests: XCTestCase {

    override func setUp() {
        super.setUp()
        continueAfterFailure = false
    }

    private func launchApp() -> XCUIApplication {
        let app = XCUIApplication()
        app.launchArguments = ["-uiTestHarness"]
        app.launch()
        return app
    }

    private func field(in app: XCUIApplication) -> XCUIElement {
        let element = app.textFields["harness.field"]
        XCTAssertTrue(element.waitForExistence(timeout: 10))
        return element
    }

    func testTypingUpdatesFieldValue() {
        let app = launchApp()
        let textField = field(in: app)
        textField.tap()
        textField.typeText("batman")
        XCTAssertEqual(textField.value as? String, "batman")
    }

    func testClearButtonEmptiesField() {
        let app = launchApp()
        let textField = field(in: app)
        textField.tap()
        textField.typeText("batman")

        let clearButton = app.buttons["harness.field.clear"]
        XCTAssertTrue(clearButton.waitForExistence(timeout: 2))
        clearButton.tap()

        XCTAssertEqual(textField.value as? String, "Search heroes")
    }

    func testErrorAppearsAndDisappears() {
        let app = launchApp()
        _ = field(in: app)

        // UI tests run in a separate process and cannot import the app module, so
        // identifiers stay as literals here. `Identifiers` unit tests guard the scheme.
        app.buttons["harness.toggleError"].tap()
        XCTAssertTrue(app.staticTexts["harness.field.error"].waitForExistence(timeout: 2))

        app.buttons["harness.toggleError"].tap()
        XCTAssertFalse(app.staticTexts["harness.field.error"].exists)
    }

    func testDisabledFieldIsNotEditable() {
        let app = launchApp()
        let textField = field(in: app)
        XCTAssertTrue(textField.isEnabled)

        app.buttons["harness.toggleDisabled"].tap()
        XCTAssertFalse(textField.isEnabled)
    }

    func testSecureToggleSwitchesFieldType() {
        let app = launchApp()
        _ = field(in: app)

        app.buttons["harness.toggleSecure"].tap()
        XCTAssertTrue(app.secureTextFields["harness.field"].waitForExistence(timeout: 2))
        XCTAssertFalse(app.textFields["harness.field"].exists)
    }

    func testAccessibilityAudit() throws {
        let app = launchApp()
        _ = field(in: app)

        // `.dynamicType` is excluded on purpose: SupesTypography uses fixed font
        // sizes (moko's UIFont is handed back unregistered, so Font.custom cannot
        // scale it). That is an app-wide design-system limitation, not a defect of
        // this component. See the Dynamic Type note in the component docs.
        let audited: XCUIAccessibilityAuditType = [
            .contrast,
            .elementDetection,
            .hitRegion,
            .sufficientElementDescription,
            .textClipped,
            .trait,
        ]

        try app.performAccessibilityAudit(for: audited) { issue in
            // Enforce only on the component under test; the harness controls are scaffolding.
            guard let identifier = issue.element?.identifier,
                  identifier.hasPrefix("harness.field") else {
                return true
            }
            return false
        }
    }
}
