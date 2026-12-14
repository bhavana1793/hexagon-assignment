
package ui.tests;

import config.ExpectedMeasurements;
import org.testng.annotations.Test;
import support.BaseUiTest;
import ui.pages.SharedAssetPage;

import io.qameta.allure.*;

@Epic("Hexagon GeoCloud")
@Feature("Shared asset measurements")
public class SharedAssetUiTest extends BaseUiTest {

    @Test(groups = "ui")
    @Story("Metric measurements")
    @Description("Verify measurement names and distances in metres")
    public void metricMeasurementsAreShown() {

        SharedAssetPage asset = new SharedAssetPage(page);

        asset.openMeasurements("METRIC");

        asset.verifyMeasurement(
                ExpectedMeasurements.MEASUREMENT_1.name(),
                ExpectedMeasurements.MEASUREMENT_1.metric()
        );

        asset.verifyMeasurement(
                ExpectedMeasurements.MEASUREMENT_2.name(),
                ExpectedMeasurements.MEASUREMENT_2.metric()
        );
    }

    @Test(groups = "ui")
    @Story("Imperial measurements")
    @Description("Verify measurement distances in feet")
    public void imperialMeasurementsAreShownInFeet() {

        SharedAssetPage asset = new SharedAssetPage(page);

        asset.openMeasurements("IMPERIAL_INTERNATIONAL_FEET");

        asset.verifyMeasurement(
                ExpectedMeasurements.MEASUREMENT_1.name(),
                ExpectedMeasurements.MEASUREMENT_1.imperial()
        );

        asset.verifyMeasurement(
                ExpectedMeasurements.MEASUREMENT_2.name(),
                ExpectedMeasurements.MEASUREMENT_2.imperial()
        );
    }
}
