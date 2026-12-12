package api;

import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Hexagon GeoCloud")
@Feature("Shared asset GraphQL API")
public class SharedAssetApiTest {

    private final GraphQlClient client = new GraphQlClient();
    private String signature;

    @BeforeClass
    public void setUp() throws Exception {
        signature = client.obtainSignature();
    }

    @Test
    @Story("Annotation measurements")
    @Description("Validate measurement titles and point coordinates returned by getAnnotationMeasurements")
    public void annotationMeasurementsAreReturned() throws Exception {
        JsonNode asset = client.getAnnotationMeasurements(signature);
        JsonNode annotations = asset.path("measurementAnnotations");

        assertEquals(annotations.size(), 2, "Expected two measurement annotations");

        Map<String, JsonNode> byTitle = new HashMap<>();
        annotations.forEach(annotation -> byTitle.put(annotation.path("title").asText(), annotation));

        assertTrue(byTitle.containsKey("measurement1"), "measurement1 should be returned");
        assertTrue(byTitle.containsKey("measurement2"), "measurement2 should be returned");

        assertMeasurementPoints(
                byTitle.get("measurement1"),
                new double[][]{
                        {16.25867527790936, -10.579873615667026, 8.377598115243018},
                        {24.619057880806338, -8.137530433900253, 8.395526081323624}
                }
        );

        assertMeasurementPoints(
                byTitle.get("measurement2"),
                new double[][]{
                        {25.066753712012186, -8.081949689609615, 8.352087453007698},
                        {32.21741748342676, -3.8821982927314878, 8.374864705838263}
                }
        );
    }

    @Test
    @Story("Asset sharing codes")
    @Description("Validate sharing code and expiry returned by getAssetSharingCodes")
    public void sharingCodeAndExpiryAreReturned() throws Exception {
        JsonNode asset = client.getAssetSharingCodes(signature);
        JsonNode sharingCodes = asset.path("sharingCodes");

        assertEquals(sharingCodes.size(), 1, "Expected one sharing code");

        JsonNode sharingCode = sharingCodes.get(0);

        assertEquals(
                sharingCode.path("sharingCodeId").asText(),
                "28ec6378-8f43-4013-9cd7-c7c0ef6cf9f3",
                "Sharing code should match the shared asset code"
        );

        assertEquals(
                sharingCode.path("expireAt").asText(),
                "2027-03-31T16:04:30.836Z",
                "Sharing code expiry should match the expected expiry"
        );
    }

    @Step("Validate points for {annotation.title}")
    private void assertMeasurementPoints(JsonNode annotation, double[][] expectedPoints) {
        JsonNode points = annotation.path("data").path("points");

        assertEquals(points.size(), expectedPoints.length, "Unexpected number of measurement points");

        for (int i = 0; i < expectedPoints.length; i++) {
            JsonNode point = points.get(i);

            assertEquals(point.path("x").asDouble(), expectedPoints[i][0], 0.000000001, "X coordinate mismatch");
            assertEquals(point.path("y").asDouble(), expectedPoints[i][1], 0.000000001, "Y coordinate mismatch");
            assertEquals(point.path("z").asDouble(), expectedPoints[i][2], 0.000000001, "Z coordinate mismatch");
        }
    }
}