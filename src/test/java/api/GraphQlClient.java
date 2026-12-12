package api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.qameta.allure.Step;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class GraphQlClient {

    private static final String ENDPOINT = "https://uat-hxdr.com/graphql";
    private static final String GROUPED_ASSET_ID = "8cfba4a4-ab33-4d24-860e-a00ae42c8154";
    private static final String SHARING_CODE_ID = "28ec6378-8f43-4013-9cd7-c7c0ef6cf9f3";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Step("Obtain signature for shared grouped asset")
    public String obtainSignature() throws Exception {
        String query = """
                query sharedGroupedAsset($sharingCodeId: ID!) {
                  sharedGroupedAsset(sharingCodeId: $sharingCodeId) {
                    __typename
                    ... on SharedGroupedAssetOutput { id auth }
                    ... on BaseErrorInterface { message }
                  }
                }
                """;

        ObjectNode variables = mapper.createObjectNode();
        variables.put("sharingCodeId", SHARING_CODE_ID);

        JsonNode response = execute("sharedGroupedAsset", query, variables, null);
        JsonNode result = response.path("data").path("sharedGroupedAsset");

        assertSuccessful(result, "SharedGroupedAssetOutput");
        return result.path("auth").asText();
    }

    @Step("Get annotation measurements")
    public JsonNode getAnnotationMeasurements(String signature) throws Exception {
        String query = """
                query getAnnotationMeasurements($groupedAssetId: ID!) {
                  asset(groupedAssetId: $groupedAssetId) {
                    __typename
                    ... on GroupedAssetOutput {
                      id
                      measurementAnnotations {
                        __typename
                        id
                        title
                        description
                        data {
                          __typename
                          measurementType
                          points { x y z }
                        }
                      }
                    }
                    ... on BaseErrorInterface { message }
                  }
                }
                """;

        return executeAssetQuery("getAnnotationMeasurements", query, signature);
    }

    @Step("Get asset sharing codes")
    public JsonNode getAssetSharingCodes(String signature) throws Exception {
        String query = """
                query getAssetSharingCodes($groupedAssetId: ID!) {
                  asset(groupedAssetId: $groupedAssetId) {
                    __typename
                    ... on GroupedAssetOutput {
                      id
                      sharingCodes {
                        __typename
                        sharingCodeId
                        expireAt
                      }
                    }
                    ... on BaseErrorInterface { message }
                  }
                }
                """;

        return executeAssetQuery("getAssetSharingCodes", query, signature);
    }

    private JsonNode executeAssetQuery(String operationName, String query, String signature) throws Exception {
        ObjectNode variables = mapper.createObjectNode();
        variables.put("groupedAssetId", GROUPED_ASSET_ID);

        JsonNode response = execute(operationName, query, variables, signature);
        JsonNode result = response.path("data").path("asset");

        assertSuccessful(result, "GroupedAssetOutput");
        return result;
    }

    private JsonNode execute(String operationName, String query, ObjectNode variables, String signature) throws Exception {
        ObjectNode payload = mapper.createObjectNode();
        payload.put("operationName", operationName);
        payload.put("query", query);
        payload.set("variables", variables);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)));

        if (signature != null) {
            requestBuilder.header("Authorization", "Signature " + signature);
        }

        HttpResponse<String> response = httpClient.send(
                requestBuilder.build(),
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new AssertionError("GraphQL HTTP status was " + response.statusCode() + ": " + response.body());
        }

        JsonNode json = mapper.readTree(response.body());

        if (json.has("errors")) {
            throw new AssertionError("GraphQL errors returned: " + json.path("errors"));
        }

        return json;
    }

    private void assertSuccessful(JsonNode result, String expectedType) {
        String actualType = result.path("__typename").asText();

        if (!expectedType.equals(actualType)) {
            String message = result.path("message").asText("No error message returned");
            throw new AssertionError("Expected " + expectedType + " but got " + actualType + ": " + message);
        }
    }
}