
package support;

import com.microsoft.playwright.*;
import io.qameta.allure.Allure;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class BaseUiTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    private final StringBuilder browserLogs = new StringBuilder();

    @BeforeMethod(alwaysRun = true)
    public void setUpBrowser() throws Exception {

        browserLogs.setLength(0);

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(
                                Boolean.parseBoolean(
                                        System.getProperty("headless", "true")
                                )
                        )
        );

        context = browser.newContext();

        context.addInitScript(
                "() => window.localStorage.clear()"
        );

        // Start Playwright tracing
        context.tracing().start(
                new Tracing.StartOptions()
                        .setScreenshots(true)
                        .setSnapshots(true)
                        .setSources(true)
        );

        page = context.newPage();

        page.setDefaultTimeout(30_000);

        // Browser console messages
        page.onConsoleMessage(message ->
                log("CONSOLE [" + message.type() + "]: "
                        + message.text())
        );

        // JavaScript errors
        page.onPageError(error ->
                log("JAVASCRIPT ERROR: " + error)
        );

        // Failed network requests
        page.onRequestFailed(request ->
                log("REQUEST FAILED: " + request.url()
                        + " | " + request.failure())
        );

        // HTTP error responses
        page.onResponse(response -> {
            if (response.status() >= 400) {
                log("HTTP ERROR: " + response.status()
                        + " | " + response.url());
            }
        });

        log("Browser started successfully.");
        log("Browser: Chromium");
        log("Headless: "
                + System.getProperty("headless", "true"));
    }

    protected void log(String message) {
        String entry = "[" + java.time.LocalDateTime.now()
                + "] " + message;

        browserLogs.append(entry).append(System.lineSeparator());

        System.out.println(entry);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser(ITestResult result) throws Exception {

        try {
            if (page != null && result.getStatus() == ITestResult.FAILURE) {

                log("TEST FAILED: " + result.getName());

                // Capture screenshot
                byte[] screenshot = page.screenshot(
                        new Page.ScreenshotOptions()
                                .setFullPage(true)
                );

                Allure.addAttachment(
                        "Failure Screenshot",
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png"
                );

                Path screenshotPath = Path.of(
                        "target", "test-artifacts",
                        result.getName() + ".png"
                );

                Files.createDirectories(screenshotPath.getParent());
                Files.write(screenshotPath, screenshot);

                log("Screenshot saved: " + screenshotPath);
            }

            // Attach browser logs to Allure
            Allure.addAttachment(
                    "Browser Execution Logs",
                    "text/plain",
                    new ByteArrayInputStream(
                            browserLogs.toString().getBytes(
                                    java.nio.charset.StandardCharsets.UTF_8
                            )
                    ),
                    ".log"
            );

            // Save Playwright trace
            if (context != null) {
                Path tracePath = Path.of(
                        "target", "test-artifacts",
                        result.getName() + "-trace.zip"
                );

                Files.createDirectories(tracePath.getParent());

                if (result.getStatus() == ITestResult.FAILURE) {
                    context.tracing().stop(
                            new Tracing.StopOptions()
                                    .setPath(tracePath)
                    );

                    Allure.addAttachment(
                            "Playwright Trace",
                            "application/zip",
                            Files.newInputStream(tracePath),
                            ".zip"
                    );
                } else {
                    context.tracing().stop();
                }
            }

        } finally {
            if (context != null) context.close();
            if (browser != null) browser.close();
            if (playwright != null) playwright.close();
        }
    }
}
