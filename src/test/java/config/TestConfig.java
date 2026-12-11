package config;

public final class TestConfig {
    public static final String ASSET_ID =
            "8cfba4a4-ab33-4d24-860e-a00ae42c8154";
    public static final String SHARING_CODE =
            "28ec6378-8f43-4013-9cd7-c7c0ef6cf9f3";

    public static String sharedAssetUrl(String unit) {
        return "https://geocloud.uat-hxdr.com/shared-asset/"
                + ASSET_ID
                + "?code=" + SHARING_CODE
                + "&measurementUnit=" + unit
                + "&previewTypes=POINT_CLOUD";
    }

    private TestConfig() {}
}
