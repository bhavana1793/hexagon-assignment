package ui;

import config.ExpectedMeasurements;
import org.testng.annotations.Test;
import support.BaseUiTest;
import io.qameta.allure.*;

@Epic("Hexagon GeoCloud")
@Feature("Shared asset measurements")
public class SharedAssetUiTest extends BaseUiTest {

    @Test
    @Story("Metric measurements")
    @Description("Validates both measurement names and distances in metres")
    public void metricMeasurementsAreShown() {
        SharedAssetPage asset = new SharedAssetPage(page);
        asset.openMeasurements("METRIC");

        asset.assertMeasurement(
                ExpectedMeasurements.MEASUREMENT_1.name(),
                ExpectedMeasurements.MEASUREMENT_1.metric());

        asset.assertMeasurement(
                ExpectedMeasurements.MEASUREMENT_2.name(),
                ExpectedMeasurements.MEASUREMENT_2.metric());
    }

    @Test
    @Story("Imperial measurements")
    @Description("Validates both measurement distances are shown in feet")
    public void imperialMeasurementsAreShownInFeet() {
        SharedAssetPage asset = new SharedAssetPage(page);
        asset.openMeasurements("IMPERIAL_INTERNATIONAL_FEET");

        asset.assertMeasurement(
                ExpectedMeasurements.MEASUREMENT_1.name(),
                ExpectedMeasurements.MEASUREMENT_1.imperial());

        asset.assertMeasurement(
                ExpectedMeasurements.MEASUREMENT_2.name(),
                ExpectedMeasurements.MEASUREMENT_2.imperial());
    }
}