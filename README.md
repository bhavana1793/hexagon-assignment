# Hexagon GeoCloud shared asset tests

Automated API and browser tests for shared assets in the Hexagon GeoCloud UAT environment. The project uses Java, Maven, TestNG, REST Assured, Playwright, and Allure.

## What the tests cover

- **API:** measurement annotations, coordinates, sharing codes, authentication errors, and malformed GraphQL.
- **Browser:** measurement names, metric and imperial distances, invalid assets, and unavailable measurements.

Tests use shared UAT data. You need network access to the UAT API and web app, and the test fixtures must remain available.

## How it fits together

```mermaid
flowchart TD
    CI["GitHub Actions<br/>pushes, pull requests, or manual run"] --> Run["Run API and UI test groups"]
    Local["Local setup<br/>JDK, Maven, Python, Chromium"] --> Run
    Run --> API["API tests<br/>TestNG + REST Assured"]
    Run --> UI["Browser tests<br/>TestNG + Playwright"]
    API --> Results["Allure results and<br/>Surefire reports"]
    UI --> Results
    Results --> Summary["Test summary and<br/>category chart"]
    Results --> Report["Allure report<br/>named API/UI suites and environment"]
    CI --> Artifacts["Workflow report artifacts"]
    Summary --> Artifacts
    Report --> Artifacts
    CI -->|main branch| Pages["Published Allure dashboard<br/>GitHub Pages"]
    Report --> Pages
```

## Set up locally

Install these tools:

- JDK 25
- Maven 3.9 or later
- Python 3
- Git

Check that Java and Maven are available:

```bash
java -version
mvn -version
python --version
```

Clone the repository and enter the project directory:

```bash
git clone https://github.com/bhavana1793/hexagon-assignment.git
cd hexagon-assignment
```

Install Playwright Chromium and its required browser dependencies:

```bash
mvn test-compile org.codehaus.mojo:exec-maven-plugin:3.8.0:java \
  -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install chromium"
```

On Linux, install Chromium's system dependencies too by using `install --with-deps chromium`.

Run API and browser tests separately. The first command cleans old results; the second keeps the API results so both groups appear in the report:

```bash
mvn clean test -Dtest.groups=api -Dtest.reportNameSuffix=API_Tests -Dheadless=true
mvn test -Dtest.groups=ui -Dtest.reportNameSuffix=UI_Tests -Dheadless=true
```

UI tests run headless by default. Use `-Dheadless=false` to show the browser.

Create the local summary and Allure report after both test groups finish:

```bash
python scripts/label_surefire_reports.py
mvn io.qameta.allure:allure-maven:3.2.0:report
python scripts/install_allure_category_graph.py
```

Open `target/site/allure-maven-plugin/index.html` to view the report.

## Reports

- Latest main-branch CI run: [View status and test summary](https://github.com/bhavana1793/hexagon-assignment/actions/runs/49340316129)
- Published Allure dashboard: [Open the report](https://bhavana1793.github.io/hexagon-assignment/)
- Local Allure HTML report: `target/site/allure-maven-plugin/`
- TestNG/Surefire reports: `target/surefire-reports/`
- Allure results: `target/allure-results/`
- Failure screenshots and Playwright traces: `target/test-artifacts/`

The Allure dashboard is titled **Hexagon GeoCloud — Allure Report** and groups tests into named API and UI suites. Its Environment section shows runtime details and available CI information, or explains when CI information is not configured. The Graphs page includes a report-only pie chart for positive and negative API and UI tests.

GitHub Actions runs both test groups on pushes and pull requests. A manual run can select all tests, API tests, or UI tests. Runs on `main` publish the Allure dashboard to GitHub Pages; other runs upload reports as workflow artifacts.
