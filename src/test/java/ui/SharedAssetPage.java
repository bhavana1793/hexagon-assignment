package ui;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import config.TestConfig;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class SharedAssetPage {
    private final Page page;

    public SharedAssetPage(Page page) {
        this.page = page;
    }
    @Step("Open shared asset and Measurements panel using {unit}")
    public void openMeasurements(String unit) {
        page.navigate(TestConfig.sharedAssetUrl(unit));
        page.evaluate("() => localStorage.clear()");
        page.reload();
        page.getByTestId("measurement-test-tag").click();
    }
    @Step("Validate {name} shows distance {distance}")
    public void assertMeasurement(String name, String distance) {
        page.getByTitle(name).click();

        assertThat(page.getByText(name,
                new Page.GetByTextOptions().setExact(true)).first())
                .isVisible();

        assertThat(page.getByText(distance,
                new Page.GetByTextOptions().setExact(true)).first())
                .isVisible();

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Navigate back")
        ).click();
    }
}