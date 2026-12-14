
package api;

import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Hexagon GeoCloud")
@Feature("Reporting demonstration")
public class ApiFailureDemoTest {

    @Test(groups = "api")
    @Story("Intentional API failure")
    @Description("Demonstrate API failure reporting and Allure attachments")
    public void demonstrateApiFailureReporting() {

        GraphQlClient client = new GraphQlClient();

        System.out.println("[API DEMO] Starting API reporting demonstration");

        String signature = client.obtainSignature();

        client.getAnnotationMeasurements(signature);

        System.out.println("[API DEMO] API request completed successfully");

        // Deliberately fail to demonstrate Allure reporting
        Assert.fail(
                "DEMO FAILURE: Intentional API assertion failure"
        );
    }
}
