
package ui.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import config.TestConfig;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class SharedAssetPage {

    private final Page page;

    // Locators
    private final Locator measurementTag;
    private final Locator navigateBackButton;

    public SharedAssetPage(Page page) {
        this.page = page;

        this.measurementTag =
                page.getByTestId("measurement-test-tag");

        this.navigateBackButton =
                page.getByRole(
                        AriaRole.BUTTON,
                        new Page.GetByRoleOptions()
                                .setName("Navigate back")
                );
    }


    @Step("Open shared asset using {unit} measurement unit")
    public void openMeasurements(String unit) {

        logStep("Opening shared asset with unit: " + unit);

        page.navigate(TestConfig.sharedAssetUrl(unit));

        logStep("Shared asset page loaded: " + page.url());

        measurementTag.click();

        logStep("Clicked measurement tag.");
    }

    @Step("Verify measurement {name} has distance {distance}")
    public void verifyMeasurement(String name, String distance) {

        logStep("Selecting measurement: " + name);

        page.getByTitle(name).click();

        logStep("Verifying measurement name: " + name);

        assertThat(
                page.getByText(
                        name,
                        new Page.GetByTextOptions().setExact(true)
                ).first()
        ).isVisible();

        logStep("Measurement name is visible.");

        logStep("Verifying distance: " + distance);

        assertThat(
                page.getByText(
                        distance,
                        new Page.GetByTextOptions().setExact(true)
                ).first()
        ).isVisible();

        logStep("Measurement distance is visible.");

        navigateBackButton.click();

        logStep("Navigated back from measurement.");
    }

    private void logStep(String message) {
        System.out.println("[UI TEST] " + message);
    }
}