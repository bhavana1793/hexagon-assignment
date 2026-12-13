
package providers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.annotations.DataProvider;

import java.io.InputStream;

public class TestDataProvider {

    private static final JsonNode TEST_DATA = loadTestData();

    private static JsonNode loadTestData() {
        try (InputStream input = TestDataProvider.class
                .getResourceAsStream("/testdata/shared-asset-test-data.json")) {

            if (input == null) {
                throw new RuntimeException("Test data JSON file not found");
            }

            return new ObjectMapper().readTree(input);

        } catch (Exception e) {
            throw new RuntimeException("Unable to load test data", e);
        }
    }

    @DataProvider(name = "measurementData")
    public static Object[][] measurementData() {
        JsonNode measurements = TEST_DATA.path("measurements");
        Object[][] data = new Object[measurements.size()][2];

        for (int i = 0; i < measurements.size(); i++) {
            JsonNode measurement = measurements.get(i);

            data[i][0] = measurement.path("title").asText();

            double[][] points = new double[measurement.path("points").size()][3];

            for (int j = 0; j < points.length; j++) {
                JsonNode point = measurement.path("points").get(j);

                for (int k = 0; k < 3; k++) {
                    points[j][k] = point.get(k).asDouble();
                }
            }

            data[i][1] = points;
        }

        return data;
    }

    @DataProvider(name = "sharingCodeData")
    public static Object[][] sharingCodeData() {
        JsonNode codes = TEST_DATA.path("sharingCodes");
        Object[][] data = new Object[codes.size()][2];

        for (int i = 0; i < codes.size(); i++) {
            JsonNode code = codes.get(i);

            data[i][0] = code.path("sharingCodeId").asText();
            data[i][1] = code.path("expireAt").asText();
        }

        return data;
    }
}
