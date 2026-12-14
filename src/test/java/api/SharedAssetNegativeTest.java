
package api;

import io.qameta.allure.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

@Epic("Hexagon GeoCloud")
@Feature("Shared asset GraphQL API - Negative tests")
public class SharedAssetNegativeTest {

    private static final String ENDPOINT =
            "https://uat-hxdr.com/graphql";

    private static final String ASSET_ID =
            "8cfba4a4-ab33-4d24-860e-a00ae42c8154";

    private static final String ASSET_QUERY = """
            query asset($groupedAssetId: ID!) {
                asset(groupedAssetId: $groupedAssetId) {
                    ... on GroupedAssetOutput {
                        __typename
                        id
                    }
                    ... on BaseErrorInterface {
                        message
                    }
                }
            }
            """;

    private Response sendRequest(
            String query,
            Map<String, Object> variables,
            String signature) {

        var request = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);

        if (signature != null) {
            request.header(
                    "Authorization",
                    "Signature " + signature
            );
        }

        return request
                .body(Map.of(
                        "operationName", "asset",
                        "query", query,
                        "variables", variables
                ))
                .when()
                .post(ENDPOINT);
    }

    private void logResponse(
            String scenario,
            Response response) {

        String body = response.asPrettyString();

        System.out.println("\n========== NEGATIVE API TEST ==========");
        System.out.println("[API] Scenario: " + scenario);
        System.out.println("[API] HTTP Status: "
                + response.getStatusCode());
        System.out.println("[API] Response:\n" + body);
        System.out.println("========================================");

        Allure.addAttachment(
                scenario + " - Response",
                "application/json",
                body,
                ".json"
        );
    }

    private void assertRequestRejected(
            Response response,
            String scenario) {

        String body = response.asString();

        boolean successfulAssetReturned =
                body.contains("GroupedAssetOutput");

        assertFalse(
                successfulAssetReturned,
                scenario + ": API unexpectedly returned a valid asset"
        );

        assertFalse(
                body.isBlank(),
                scenario + ": API returned an empty response"
        );
    }

    @Test(groups = "api")
    @Story("Missing authentication")
    @Description("Verify that asset access is rejected without a signature")
    public void assetRequestWithoutSignatureIsRejected() {

        Response response = sendRequest(
                ASSET_QUERY,
                Map.of("groupedAssetId", ASSET_ID),
                null
        );

        logResponse("Missing authentication signature", response);

        assertRequestRejected(
                response,
                "Missing authentication signature"
        );
    }

    @Test(groups = "api")
    @Story("Invalid authentication")
    @Description("Verify that an invalid signature cannot access an asset")
    public void assetRequestWithInvalidSignatureIsRejected() {

        Response response = sendRequest(
                ASSET_QUERY,
                Map.of("groupedAssetId", ASSET_ID),
                "invalid-test-signature"
        );

        logResponse("Invalid authentication signature", response);

        assertRequestRejected(
                response,
                "Invalid authentication signature"
        );
    }

    @Test(groups = "api")
    @Story("Malformed GraphQL query")
    @Description("Verify that malformed GraphQL syntax returns an error")
    public void malformedGraphQlQueryReturnsError() {

        String malformedQuery = """
                query asset($groupedAssetId: ID!) {
                    asset(groupedAssetId: $groupedAssetId) {
                        id
                        measurementAnnotations {
                """;

        Response response = sendRequest(
                malformedQuery,
                Map.of("groupedAssetId", ASSET_ID),
                null
        );

        logResponse("Malformed GraphQL query", response);

        String body = response.asString();

        boolean errorReturned =
                response.getStatusCode() >= 400
                        || body.contains("\"errors\"");

        assertTrue(
                errorReturned,
                "Expected a GraphQL syntax error or HTTP error"
        );
    }
}
