package support;

import org.testng.IExecutionListener;
import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlClass;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class AllureReportMetadataListener
        implements IExecutionListener, IAlterSuiteListener {

    @Override
    public void alter(List<XmlSuite> suites) {
        for (XmlSuite suite : suites) {
            boolean hasApiTests = false;
            boolean hasUiTests = false;

            for (XmlTest test : suite.getTests()) {
                for (XmlClass testClass : test.getClasses()) {
                    String className = testClass.getName();
                    hasApiTests |= className.startsWith("api.");
                    hasUiTests |= className.startsWith("ui.");
                }
            }

            String testSuiteName;
            if (hasApiTests && hasUiTests) {
                testSuiteName = "Shared Asset API and UI Tests";
            } else if (hasApiTests) {
                testSuiteName = "Shared Asset GraphQL API";
            } else if (hasUiTests) {
                testSuiteName = "Shared Asset UI Tests";
            } else {
                testSuiteName = "Hexagon GeoCloud Tests";
            }

            suite.setName(testSuiteName);
            for (XmlTest test : suite.getTests()) {
                test.setName("Hexagon GeoCloud Test Cases");
            }
        }
    }

    @Override
    public void onExecutionStart() {
        Path resultsDirectory = Path.of(
                System.getProperty("allure.results.directory", "target/allure-results")
        );

        try {
            Files.createDirectories(resultsDirectory);
            writeEnvironment(resultsDirectory.resolve("environment.properties"));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to write Allure report metadata to " + resultsDirectory,
                    e
            );
        }
    }

    private void writeEnvironment(Path path) throws IOException {
        Properties environment = new Properties();
        if (Files.isRegularFile(path)) {
            try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                environment.load(reader);
            }
        }

        String currentGroups = firstConfigured(
                System.getProperty("test.groups"),
                System.getenv("TEST_TYPE")
        );
        String testGroups = mergeGroups(
                environment.getProperty("Test groups"),
                currentGroups
        );
        boolean includesUiTests = Arrays.stream(testGroups.split(","))
                .map(String::trim)
                .anyMatch("ui"::equalsIgnoreCase);
        String browser = "Not configured";
        String headless = "Not configured";
        if (!"Not configured".equals(testGroups)) {
            browser = includesUiTests
                    ? "Chromium (UI tests)"
                    : "Not applicable (API-only run)";
            if (includesUiTests) {
                String configuredHeadless = Arrays.stream(currentGroups.split(","))
                        .map(String::trim)
                        .anyMatch("ui"::equalsIgnoreCase)
                        ? System.getProperty("headless")
                        : null;
                headless = hasText(configuredHeadless)
                        ? configuredHeadless
                        : environment.getProperty("Headless", "true");
                if (!hasText(headless)
                        || "Not applicable (API-only run)".equals(headless)) {
                    headless = "true";
                }
            } else {
                headless = "Not applicable (API-only run)";
            }
        }

        environment.setProperty("Project", "Hexagon GeoCloud");
        environment.setProperty("Java version", System.getProperty("java.version", "Not available"));
        environment.setProperty(
                "Operating system",
                System.getProperty("os.name", "Not available")
                        + " "
                        + System.getProperty("os.version", "")
                        + " ("
                        + System.getProperty("os.arch", "unknown")
                        + ")"
        );
        environment.setProperty("Test groups", testGroups);
        environment.setProperty("Browser", browser);
        environment.setProperty("Headless", headless);

        Map<String, String> runMetadata = new LinkedHashMap<>();
        for (String key : List.of(
                "CI provider",
                "Workflow",
                "Run ID",
                "Run number",
                "Branch",
                "Commit"
        )) {
            addIfConfigured(runMetadata, key, environment.getProperty(key));
        }
        addIfConfigured(runMetadata, "CI provider", System.getenv("GITHUB_ACTIONS") == null
                ? null : "GitHub Actions");
        addIfConfigured(runMetadata, "Workflow", System.getenv("GITHUB_WORKFLOW"));
        addIfConfigured(runMetadata, "Run ID", System.getenv("GITHUB_RUN_ID"));
        addIfConfigured(runMetadata, "Run number", System.getenv("GITHUB_RUN_NUMBER"));
        addIfConfigured(runMetadata, "Branch", System.getenv("GITHUB_REF_NAME"));
        addIfConfigured(runMetadata, "Commit", System.getenv("GITHUB_SHA"));

        environment.setProperty(
                "Test run metadata",
                runMetadata.isEmpty()
                        ? "Not configured; local runtime details are shown."
                        : "Available CI metadata is listed below."
        );
        runMetadata.forEach(environment::setProperty);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            environment.store(writer, "Hexagon GeoCloud test-run environment");
        }
    }

    private static String firstConfigured(String... values) {
        for (String value : values) {
            if (hasText(value)) {
                return value;
            }
        }
        return "Not configured";
    }

    private static String mergeGroups(String... values) {
        LinkedHashSet<String> groups = new LinkedHashSet<>();
        for (String value : values) {
            if (hasText(value) && !"Not configured".equalsIgnoreCase(value)) {
                Arrays.stream(value.split(","))
                        .map(String::trim)
                        .filter(AllureReportMetadataListener::hasText)
                        .forEach(groups::add);
            }
        }
        return groups.isEmpty() ? "Not configured" : String.join(", ", groups);
    }

    private static void addIfConfigured(
            Map<String, String> metadata,
            String key,
            String value) {
        if (hasText(value)) {
            metadata.put(key, value);
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
