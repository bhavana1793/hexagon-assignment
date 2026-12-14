# Hexagon GeoCloud Shared Asset Tests

Automated API and browser tests for shared assets in the Hexagon GeoCloud UAT environment. The project uses Java, Maven, TestNG, REST Assured, Playwright, and Allure.

## What is covered

- GraphQL API checks for measurement annotations, 3D coordinates, and sharing-code details.
- Negative API checks for missing or invalid authentication and malformed GraphQL.
- Browser checks for measurement names and metric/imperial distances.
- Negative browser checks for invalid assets and unavailable measurements.
- Allure attachments, browser logs, screenshots, and Playwright traces to help diagnose failures.

## Prerequisites

- JDK 25
- Maven 3.9.0 or later
- Internet access to the Hexagon GeoCloud UAT API and web application

## Run the tests

Install the Playwright Chromium browser and its system dependencies:

```bash
mvn test-compile org.codehaus.mojo:exec-maven-plugin:3.8.0:java \
  -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install --with-deps chromium"
```

Run the suite:

```bash
mvn clean test -Dheadless=true
```

Choose which suite to run with the `test.groups` property. The default is `api,ui`:

```bash
mvn clean test -Dtest.groups=api -Dheadless=true
mvn clean test -Dtest.groups=ui -Dheadless=true
mvn clean test -Dtest.groups=api,ui -Dheadless=true
```

`headless` defaults to `true`; set `-Dheadless=false` to run the browser tests with a visible browser.

The suite includes `ApiFailureDemoTest` and `UiFailureDemoTest`, which deliberately fail after exercising failure reporting. A full test run is therefore expected to exit with failures for those two demo tests. To run the other tests without the demos:

```bash
mvn clean test -Dheadless=true '-Dtest=*,!ApiFailureDemoTest,!UiFailureDemoTest'
```

Generate the Allure report from the test results (including after a failing test run):

```bash
mvn io.qameta.allure:allure-maven:3.2.0:report
```

## Reports and test artifacts

- Allure HTML report: `target/site/allure-maven-plugin/`
- TestNG/Surefire reports: `target/surefire-reports/`
- Allure raw results: `target/allure-results/`
- Failure screenshots and Playwright traces: `target/test-artifacts/`

GitHub Actions runs the test suite on pushes, pull requests, and manual dispatch. It publishes the Allure report to GitHub Pages for non-pull-request runs and uploads the test reports and artifacts for all runs.

## Project layout

```text
src/
  main/java/                 Maven starter application
  test/java/api/             GraphQL client and API tests
  test/java/config/          Shared asset and expected measurement settings
  test/java/models/          API response models
  test/java/providers/        JSON-backed TestNG data providers
  test/java/support/         Playwright setup, teardown, and diagnostics
  test/java/ui/              Page object and browser tests
  test/resources/testdata/   Shared asset API test data
```

The API and browser tests target shared-asset fixture data in the UAT environment. If that fixture changes or expires, update the corresponding IDs and URL settings in `GraphQlClient` and `TestConfig`, along with expected values in the test data and measurement configuration. The suite depends on this external UAT service and is not fully self-contained.
