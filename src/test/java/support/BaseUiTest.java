
package support;

import com.microsoft.playwright.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseUiTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeMethod
    public void setUpBrowser() {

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

        // Clear local storage before application scripts execute.
        context.addInitScript(
                "() => window.localStorage.clear()"
        );

        page = context.newPage();

        page.setDefaultTimeout(30_000);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser() {

        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}
