# Hexagon GeoCloud Shared Asset Tests

Automated API and browser tests for shared assets in the Hexagon GeoCloud UAT environment. The project uses Java, Maven, TestNG, REST Assured, Playwright, and Allure.

## What is covered

- GraphQL API checks for measurement annotations, 3D coordinates, and sharing-code details.
- Negative API checks for missing or invalid authentication and malformed GraphQL.
- Browser checks for measurement names and metric/imperial distances.
- Negative browser checks for invalid assets and unavailable measurements.
- Allure attachments, browser logs, screenshots, and Playwright traces to help diagnose failures.

## Framework architecture

```mermaid
flowchart TD
    CI["GitHub Actions<br/>push/PR: both suites<br/>manual: all, API, or UI"] --> Maven["Maven + Surefire<br/>TestNG groups"]
    Maven --> ApiTests["API tests<br/>positive and negative"]
    Maven --> UiTests["UI tests<br/>positive and negative"]

    Json["JSON test data"] --> Provider["TestDataProvider"] --> ApiTests
    ApiTests --> Client["GraphQlClient<br/>REST Assured"]
    Client --> Models["GraphQL response models"]
    Models --> ApiTests
    Client <--> Api["GeoCloud UAT<br/>GraphQL API"]

    Config["TestConfig<br/>ExpectedMeasurements"] --> UiTests
    UiTests --> Page["SharedAssetPage<br/>page object"]
    UiTests --> UiBase["BaseUiTest<br/>browser lifecycle"]
    UiBase --> Browser["Playwright<br/>Chromium"]
    Browser --> Page
    Page <--> Web["GeoCloud UAT<br/>web application"]

    Client --> Allure["Allure results<br/>API request/response attachments"]
    UiBase --> Diagnostics["Failure diagnostics<br/>screenshots, browser logs, traces"]
    Diagnostics --> Allure
    Maven --> Surefire["Surefire XML reports<br/>API_Tests / UI_Tests"]
    Allure --> Html["Allure HTML report"]
    Surefire --> Artifacts["Uploaded test reports and artifacts"]
    Html --> Artifacts
    CI --> Artifacts
```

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

Run both suites with separate Surefire reports:

```bash
mvn clean test -Dtest.groups=api -Dtest.reportNameSuffix=API_Tests -Dheadless=true
mvn test -Dtest.groups=ui -Dtest.reportNameSuffix=UI_Tests -Dheadless=true
```

Run only one suite with the `test.groups` property:

```bash
mvn clean test -Dtest.groups=api -Dtest.reportNameSuffix=API_Tests -Dheadless=true
mvn clean test -Dtest.groups=ui -Dtest.reportNameSuffix=UI_Tests -Dheadless=true
```

The API and UI Surefire reports are generated separately as `TEST-API_Tests.xml` and `TEST-UI_Tests.xml`; each lists its individual test methods. GitHub Actions also adds named API/UI sections with test names to the run summary. In the Allure report, open **Graphs** to see a labeled pie chart of positive/negative API/UI test cases. This is a graph widget, not a synthetic test, so Allure and Surefire test counts remain unchanged. When manually dispatching the workflow, select `all`, `api`, or `ui`. Push and pull request runs always execute both suites and upload both reports.

The Allure dashboard uses the title `Hexagon GeoCloud — Allure Report`, groups cases into named API and UI feature suites, and adds runtime and available CI run metadata to its Environment section. If no CI run metadata is available, the section says so and still shows the local runtime details.

`headless` defaults to `true`; set `-Dheadless=false` to run the browser tests with a visible browser.

Generate the Allure report from the test results (including after a failing test run):

```bash
python3 scripts/label_surefire_reports.py
mvn io.qameta.allure:allure-maven:3.2.0:report
python3 scripts/install_allure_category_graph.py
```

## Reports and test artifacts

- Latest main-branch CI run summary: [View the successful run](https://github.com/bhavana1793/hexagon-assignment/actions/runs/49309557880)
- Published Allure report from that run: [Open the dashboard](https://bhavana1793.github.io/hexagon-assignment/)
- Allure HTML report: `target/site/allure-maven-plugin/`
- TestNG/Surefire reports: `target/surefire-reports/`
- Allure raw results: `target/allure-results/`
- Failure screenshots and Playwright traces: `target/test-artifacts/`

GitHub Actions runs the test suites on pushes, pull requests, and manual dispatch. It publishes the Allure report to GitHub Pages for runs on `main`; other branches and pull requests upload the test reports and artifacts without deploying.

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
