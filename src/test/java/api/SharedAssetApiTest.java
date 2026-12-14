
package api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import models.GroupedAsset;
import models.MeasurementAnnotation;
import models.Point3D;
import models.SharingCode;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import providers.TestDataProvider;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

@Epic("Hexagon GeoCloud")
@Feature("Shared asset GraphQL API")
public class SharedAssetApiTest {

    private final GraphQlClient client = new GraphQlClient();

    private String signature;
    private GroupedAsset measurementsResponse;
    private GroupedAsset sharingCodesResponse;

    @BeforeClass(alwaysRun = true)
    public void setUp() {

        // Obtain authentication signature once
        signature = client.obtainSignature();

        // Fetch API responses once and cache them
        measurementsResponse =
                client.getAnnotationMeasurements(signature);

        sharingCodesResponse =
                client.getAssetSharingCodes(signature);
    }

    @Test(
            groups = "api",
            dataProvider = "measurementData",
            dataProviderClass = TestDataProvider.class
    )
    @Story("Annotation measurements")
    @Description("Validate measurement names and coordinates")
    public void annotationMeasurementsAreReturned(
            String measurementTitle,
            double[][] expectedPoints) {

        List<MeasurementAnnotation> annotations =
                measurementsResponse.getMeasurementAnnotations();

        assertNotNull(annotations, "Measurement annotations should not be null");

        assertEquals(
                annotations.size(),
                2,
                "Expected exactly two measurements"
        );

        MeasurementAnnotation annotation = null;

        for (MeasurementAnnotation item : annotations) {
            if (measurementTitle.equals(item.getTitle())) {
                annotation = item;
                break;
            }
        }

        assertNotNull(
                annotation,
                measurementTitle + " should be returned"
        );

        assertMeasurementPoints(annotation, expectedPoints);
    }

    @Test(
            groups = "api",
            dataProvider = "sharingCodeData",
            dataProviderClass = TestDataProvider.class
    )
    @Story("Asset sharing codes")
    @Description("Validate sharing code and expiry")
    public void sharingCodeAndExpiryAreReturned(
            String expectedCodeId,
            String expectedExpiry) {

        List<SharingCode> sharingCodes =
                sharingCodesResponse.getSharingCodes();

        assertNotNull(sharingCodes, "Sharing codes should not be null");

        assertEquals(
                sharingCodes.size(),
                1,
                "Expected one sharing code"
        );

        SharingCode sharingCode = sharingCodes.get(0);

        assertEquals(
                sharingCode.getSharingCodeId(),
                expectedCodeId,
                "Sharing code ID mismatch"
        );

        assertEquals(
                sharingCode.getExpireAt(),
                expectedExpiry,
                "Sharing code expiry mismatch"
        );
    }

    @Step("Validate measurement coordinates")
    private void assertMeasurementPoints(
            MeasurementAnnotation annotation,
            double[][] expectedPoints) {

        List<Point3D> points =
                annotation.getData().getPoints();

        assertNotNull(points, "Measurement points should not be null");

        assertEquals(
                points.size(),
                expectedPoints.length,
                "Unexpected number of measurement points"
        );

        for (int i = 0; i < expectedPoints.length; i++) {

            Point3D point = points.get(i);

            assertEquals(
                    point.getX(),
                    expectedPoints[i][0],
                    0.000000001,
                    "X coordinate mismatch"
            );

            assertEquals(
                    point.getY(),
                    expectedPoints[i][1],
                    0.000000001,
                    "Y coordinate mismatch"
            );

            assertEquals(
                    point.getZ(),
                    expectedPoints[i][2],
                    0.000000001,
                    "Z coordinate mismatch"
            );
        }
    }
}
