
package api;

import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.*;
import io.qameta.allure.Allure;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class GraphQlClient {

    private static final String ENDPOINT =
            "https://uat-hxdr.com/graphql";

    private static final String GROUPED_ASSET_ID =
            "8cfba4a4-ab33-4d24-860e-a00ae42c8154";

    private static final String SHARING_CODE_ID =
            "28ec6378-8f43-4013-9cd7-c7c0ef6cf9f3";


    // GraphQL query to obtain the authentication signature
    private static final String SHARED_GROUPED_ASSET_QUERY = """
            query sharedGroupedAsset($sharingCodeId: ID!) {
                sharedGroupedAsset(sharingCodeId: $sharingCodeId) {
                    ... on SharedGroupedAssetOutput {
                        __typename
                        id
                        auth
                    }
                    ... on BaseErrorInterface {
                        message
                    }
                }
            }
            """;


    // GraphQL query to retrieve measurement annotations
    private static final String MEASUREMENT_ANNOTATIONS_QUERY = """
            query asset($groupedAssetId: ID!) {
                asset(groupedAssetId: $groupedAssetId) {
                    ... on GroupedAssetOutput {
                        __typename
                        id
                        measurementAnnotations {
                            __typename
                            id
                            title
                            description
                            data {
                                __typename
                                measurementType
                                points {
                                    x
                                    y
                                    z
                                }
                            }
                        }
                    }
                    ... on BaseErrorInterface {
                        message
                    }
                }
            }
            """;


    // GraphQL query to retrieve sharing codes
    private static final String SHARING_CODES_QUERY = """
            query asset($groupedAssetId: ID!) {
                asset(groupedAssetId: $groupedAssetId) {
                    ... on GroupedAssetOutput {
                        __typename
                        id
                        sharingCodes {
                            __typename
                            sharingCodeId
                            expireAt
                        }
                    }
                    ... on BaseErrorInterface {
                        message
                    }
                }
            }
            """;


    // Generic method to execute GraphQL requests

    private <T> GraphQlResponse<T> execute(
            String operationName,
            String query,
            Map<String, Object> variables,
            String signature,
            TypeRef<GraphQlResponse<T>> responseType) {

        System.out.println("\n========== API TEST START ==========");
        System.out.println("[API] Operation: " + operationName);
        System.out.println("[API] Endpoint: " + ENDPOINT);
        System.out.println("[API] Variables: " + variables);
        System.out.println("[API] Authentication: "
                + (signature != null ? "Signature provided (masked)" : "No signature"));

        Map<String, Object> payload = Map.of(
                "operationName", operationName,
                "query", query,
                "variables", variables
        );

        String requestDetails =
                "Endpoint: " + ENDPOINT +
                        "\nOperation: " + operationName +
                        "\nVariables: " + variables +
                        "\nQuery:\n" + query +
                        "\nAuthentication: " +
                        (signature != null ? "Provided (masked)" : "Not provided");

        Allure.addAttachment(
                "GraphQL Request - " + operationName,
                "text/plain",
                requestDetails,
                ".txt"
        );

        var request = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);

        if (signature != null) {
            request.header("Authorization", "Signature " + signature);
        }

        long startTime = System.currentTimeMillis();

        Response httpResponse = request
                .body(payload)
                .when()
                .post(ENDPOINT);

        long responseTime = System.currentTimeMillis() - startTime;

        int statusCode = httpResponse.getStatusCode();
        String responseBody = httpResponse.asPrettyString();

        System.out.println("[API] HTTP Status: " + statusCode);
        System.out.println("[API] Response Time: " + responseTime + " ms");
        System.out.println("[API] Response Body:\n" + responseBody);

        Allure.addAttachment(
                "GraphQL Response - " + operationName,
                "application/json",
                responseBody,
                ".json"
        );

        Allure.addAttachment(
                "Execution Details - " + operationName,
                "text/plain",
                "HTTP Status: " + statusCode +
                        "\nResponse Time: " + responseTime + " ms",
                ".txt"
        );

        System.out.println("========== API TEST END ==========\n");

        if (statusCode != 200) {
            throw new AssertionError(
                    "Unexpected HTTP status: " + statusCode
            );
        }

        GraphQlResponse<T> response = httpResponse.as(responseType);

        if (response.getErrors() != null
                && !response.getErrors().isEmpty()) {

            String errors = response.getErrors().stream()
                    .map(GraphQlError::getMessage)
                    .toList()
                    .toString();

            throw new AssertionError(
                    "GraphQL errors returned: " + errors
            );
        }

        if (response.getData() == null) {
            throw new AssertionError(
                    "GraphQL response did not contain data"
            );
        }

        return response;
    }



    // Obtain authentication signature
    public String obtainSignature() {

        Map<String, Object> variables =
                Map.of("sharingCodeId", SHARING_CODE_ID);

        GraphQlResponse<SharedGroupedAssetData> response =
                execute(
                        "sharedGroupedAsset",
                        SHARED_GROUPED_ASSET_QUERY,
                        variables,
                        null,
                        new TypeRef<GraphQlResponse<SharedGroupedAssetData>>() {}
                );

        SharedGroupedAsset result =
                response.getData().getSharedGroupedAsset();

        if (result == null) {
            throw new AssertionError("Shared grouped asset is null");
        }

        if (!"SharedGroupedAssetOutput".equals(result.getTypename())) {
            throw new AssertionError(
                    "Unexpected response type: " + result.getTypename()
            );
        }

        if (result.getAuth() == null || result.getAuth().isBlank()) {
            throw new AssertionError("Authentication signature is missing");
        }

        return result.getAuth();
    }


    // Retrieve measurement annotations
    public GroupedAsset getAnnotationMeasurements(String signature) {

        Map<String, Object> variables =
                Map.of("groupedAssetId", GROUPED_ASSET_ID);

        GraphQlResponse<AssetQueryData> response =
                execute(
                        "asset",
                        MEASUREMENT_ANNOTATIONS_QUERY,
                        variables,
                        signature,
                        new TypeRef<GraphQlResponse<AssetQueryData>>() {}
                );

        GroupedAsset asset = response.getData().getAsset();

        assertSuccessful(asset);

        return asset;
    }


    // Retrieve sharing codes
    public GroupedAsset getAssetSharingCodes(String signature) {

        Map<String, Object> variables =
                Map.of("groupedAssetId", GROUPED_ASSET_ID);

        GraphQlResponse<AssetQueryData> response =
                execute(
                        "asset",
                        SHARING_CODES_QUERY,
                        variables,
                        signature,
                        new TypeRef<GraphQlResponse<AssetQueryData>>() {}
                );

        GroupedAsset asset = response.getData().getAsset();

        assertSuccessful(asset);

        return asset;
    }


    // Validate GraphQL response type
    private void assertSuccessful(GroupedAsset asset) {

        if (asset == null) {
            throw new AssertionError("Asset response is null");
        }

        if (!"GroupedAssetOutput".equals(asset.getTypename())) {
            throw new AssertionError(
                    "GraphQL returned an error: " + asset.getMessage()
            );
        }
    }
}
