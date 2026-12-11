package config;

public final class ExpectedMeasurements {
    public record Measurement(String name, String metric, String imperial) {}

    public static final Measurement MEASUREMENT_1 =
            new Measurement("measurement1", "8.7098 m", "28.5756'");

    public static final Measurement MEASUREMENT_2 =
            new Measurement("measurement2", "8.2928 m", "27.2073'");

    private ExpectedMeasurements() {}
}