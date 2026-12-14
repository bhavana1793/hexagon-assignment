
package ui.tests;

import config.TestConfig;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import support.BaseUiTest;

@Epic("Hexagon GeoCloud")
@Feature("Reporting demonstration")
public class UiFailureDemoTest extends BaseUiTest {

    @Test(groups = "ui")
    @Story("Intentional UI failure")
    @Description("Demonstrate screenshot, browser logs and trace on failure")
    public void demonstrateUiFailureReporting() {

        System.out.println("[UI DEMO] Starting UI reporting demonstration");

        page.navigate(TestConfig.sharedAssetUrl("METRIC"));

        System.out.println("[UI DEMO] Page opened: " + page.url());

        // Deliberately fail to demonstrate screenshot capture
        Assert.fail(
                "DEMO FAILURE: Intentional UI assertion failure"
        );
    }
}
