
package api;

import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.*;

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

        Map<String, Object> payload = Map.of(
                "operationName", operationName,
                "query", query,
                "variables", variables
        );

        var request = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);

        if (signature != null) {
            request.header(
                    "Authorization",
                    "Signature " + signature
            );
        }

        Response httpResponse = request
                .body(payload)
                .when()
                .post(ENDPOINT);

        httpResponse.then().statusCode(200);

        GraphQlResponse<T> response =
                httpResponse.as(responseType);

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

        assert result != null : "Shared grouped asset is null";

        assert "SharedGroupedAssetOutput".equals(result.getTypename())
                : "Unexpected response type: " + result.getTypename();

        assert result.getAuth() != null
                && !result.getAuth().isBlank()
                : "Authentication signature is missing";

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

        assert asset != null : "Asset response is null";

        if (!"GroupedAssetOutput".equals(asset.getTypename())) {
            throw new AssertionError(
                    "GraphQL returned an error: " + asset.getMessage()
            );
        }
    }
}
