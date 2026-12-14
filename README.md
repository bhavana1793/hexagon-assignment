# Hexagon GeoCloud shared asset tests

Automated API and browser tests for shared assets in the Hexagon GeoCloud UAT environment. The project uses Java, Maven, TestNG, REST Assured, Playwright, and Allure.

## What the tests cover

- API: measurement annotations, coordinates, sharing codes, authentication errors, and malformed GraphQL.
- Browser: measurement names and metric/imperial distances, plus invalid assets and measurements.

The tests use shared UAT data, so they need network access and valid fixtures.

## Requirements

- JDK 25
- Maven 3.9 or later
- Network access to the GeoCloud UAT API and web app

## Run the tests

Install Playwright's Chromium browser and system dependencies:

```bash
mvn test-compile org.codehaus.mojo:exec-maven-plugin:3.8.0:java \
  -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install --with-deps chromium"
```

Run API and browser tests with separate reports:

```bash
mvn clean test -Dtest.groups=api -Dtest.reportNameSuffix=API_Tests -Dheadless=true
mvn test -Dtest.groups=ui -Dtest.reportNameSuffix=UI_Tests -Dheadless=true
```

Set `-Dheadless=false` to show the browser while UI tests run.

## Reports
```bash
mvn clean test -Dtest.groups=api -Dtest.reportNameSuffix=API_Tests -Dheadless=true
mvn clean test -Dtest.groups=ui -Dtest.reportNameSuffix=UI_Tests -Dheadless=true
```

The API and UI Surefire reports are generated separately as `TEST-API_Tests.xml` and `TEST-UI_Tests.xml`; each lists its individual test methods. GitHub Actions also adds named API/UI sections with test names to the run summary. In the Allure report, open **Graphs** to see a labeled pie chart of positive/negative API/UI test cases. This is a graph widget, not a synthetic test, so Allure and Surefire test counts remain unchanged. When manually dispatching the workflow, select `all`, `api`, or `ui`. Push and pull request runs always execute both suites and upload both reports.

- Latest main-branch CI run: [View status and test summary](https://github.com/bhavana1793/hexagon-assignment/actions/runs/49340316129)
- Published Allure dashboard: [Open the report](https://bhavana1793.github.io/hexagon-assignment/)
- Local Allure HTML report: `target/site/allure-maven-plugin/`
- TestNG/Surefire reports: `target/surefire-reports/`
- Allure results: `target/allure-results/`
- Failure screenshots and Playwright traces: `target/test-artifacts/`

Generate the Allure report locally from test results with:

```bash
python3 scripts/label_surefire_reports.py
mvn io.qameta.allure:allure-maven:3.2.0:report
python3 scripts/install_allure_category_graph.py
```

The Allure dashboard is titled **Hexagon GeoCloud — Allure Report** and uses named API and UI suites. Its Environment section shows the Java version, operating system, test groups, browser settings, and available CI details. If CI details are missing, the report says so and shows local runtime information. A report-only pie chart groups tests by API/UI and positive/negative category.

GitHub Actions runs both test groups on pushes and pull requests. A manual run can select all tests, API tests, or UI tests. Runs on `main` publish the Allure dashboard to GitHub Pages; other runs upload the reports as workflow artifacts.
