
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

        page.navigate(TestConfig.sharedAssetUrl(unit));

        measurementTag.click();
    }

    @Step("Verify measurement {name} has distance {distance}")
    public void verifyMeasurement(String name, String distance) {

        page.getByTitle(name).click();

        assertThat(
                page.getByText(
                        name,
                        new Page.GetByTextOptions().setExact(true)
                ).first()
        ).isVisible();

        assertThat(
                page.getByText(
                        distance,
                        new Page.GetByTextOptions().setExact(true)
                ).first()
        ).isVisible();

        navigateBackButton.click();
    }
}
