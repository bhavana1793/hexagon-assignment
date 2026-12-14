
package ui.tests;

import com.microsoft.playwright.Locator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;
import support.BaseUiTest;
import config.TestConfig;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;

@Epic("Hexagon GeoCloud")
@Feature("Shared asset UI - Negative tests")
public class SharedAssetNegativeTest extends BaseUiTest {

    @Test(groups = "ui")
    @Story("Invalid shared asset")
    @Description("Verify that an invalid asset ID does not display measurement content")
    public void invalidAssetIdDoesNotDisplayMeasurements() {

        System.out.println("[UI NEGATIVE] Testing invalid asset ID");

        String invalidUrl = TestConfig.sharedAssetUrl("METRIC")
                .replace(TestConfig.ASSET_ID, "invalid-asset-id");

        System.out.println("[UI NEGATIVE] URL: " + invalidUrl);

        page.navigate(invalidUrl);

        Locator measurementTag =
                page.getByTestId("measurement-test-tag");

        assertThat(measurementTag).not().isVisible();

        System.out.println(
                "[UI NEGATIVE] Measurement tag is not visible for invalid asset."
        );
    }

    @Test(groups = "ui")
    @Story("Invalid measurement selection")
    @Description("Verify that a measurement which does not exist cannot be selected")
    public void invalidMeasurementIsNotAvailable() {

        System.out.println("[UI NEGATIVE] Testing invalid measurement name");

        page.navigate(TestConfig.sharedAssetUrl("METRIC"));

        Locator invalidMeasurement =
                page.getByTitle("NonExistingMeasurement123");

        assertEquals(
                invalidMeasurement.count(),
                0,
                "Non-existing measurement should not be available"
        );

        System.out.println(
                "[UI NEGATIVE] Non-existing measurement was not found."
        );
    }
}
