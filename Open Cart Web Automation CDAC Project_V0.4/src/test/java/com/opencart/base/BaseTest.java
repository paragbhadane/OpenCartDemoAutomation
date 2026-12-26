package com.opencart.base;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.opencart.config.ConfigReader;
import com.opencart.driver.DriverFactory;
import com.opencart.driver.DriverManager;
import com.opencart.enums.BrowserType;
import com.opencart.reports.ReportManager;

/**
 * Centralized Playwright browser, context, failure tracing, timeout, and PageManager lifecycle.
 * Supports optional TestNG "browser" parameter for cross-browser execution and ThreadLocal isolation.
 */
public class BaseTest {

    private static final ThreadLocal<PageManager> pageManagerThread = new ThreadLocal<>();
    private static final Logger log = LogManager.getLogger(BaseTest.class);

    protected Page page;
    protected PageManager pages;
    protected BrowserContext context;

    protected PageManager getPages() {
        return pageManagerThread.get();
    }

    /**
     * Asserts that two product map lists contain identical entries (name, quantity, price)
     * regardless of OpenCart's database product_id ordering.
     */
    protected static void assertProductMapListsMatch(
            List<Map<String, String>> actual,
            List<Map<String, String>> expected,
            String message) {
        List<Map<String, String>> sortedActual = new ArrayList<>(actual);
        List<Map<String, String>> sortedExpected = new ArrayList<>(expected);
        Comparator<Map<String, String>> byName =
                Comparator.comparing(m -> m.getOrDefault("productName", ""));
        sortedActual.sort(byName);
        sortedExpected.sort(byName);
        Assert.assertEquals(sortedActual, sortedExpected, message);
    }

    @Parameters({ "browser" })
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String suiteBrowser) {
        log.info("========== Test Execution Started ==========");
        try {
            String browserName = (suiteBrowser != null && !suiteBrowser.isBlank())
                    ? suiteBrowser.trim()
                    : ConfigReader.getProperty("browser");
            String headlessValue = ConfigReader.getProperty("headless");
            boolean isHeadless = Boolean.parseBoolean(headlessValue);
            BrowserType browserType = BrowserType.fromString(browserName);

            DriverManager.setBrowser(DriverFactory.createDriver(browserName, headlessValue));

            Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();
            if (browserType.isChromiumBased() && !isHeadless) {
                contextOptions.setViewportSize(null);
            } else {
                contextOptions.setViewportSize(1440, 900);
            }

            context = DriverManager.getBrowser().newContext(contextOptions);
            DriverManager.setBrowserContext(context);

            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true));

            page = context.newPage();
            double defaultTimeoutMs = ConfigReader.getInt("explicitWait") * 1000.0;
            double navTimeoutMs = ConfigReader.getInt("pageLoadTimeout") * 1000.0;
            page.setDefaultTimeout(defaultTimeoutMs);
            page.setDefaultNavigationTimeout(navTimeoutMs);
            PlaywrightAssertions.setDefaultAssertionTimeout(defaultTimeoutMs);
            DriverManager.setPage(page);

            page.navigate(ConfigReader.getProperty("url"));

            pages = new PageManager(page);
            pageManagerThread.set(pages);

            log.info("Browser initialized successfully: {}", browserName);
        } catch (Exception e) {
            log.error("Failed to initialize browser", e);
            try {
                DriverFactory.quitDriver();
            } finally {
                pageManagerThread.remove();
            }
            throw e;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("Closing browser");
        String testName = result.getMethod().getMethodName();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        try {
            BrowserContext activeContext = DriverManager.getBrowserContext();
            if (activeContext != null) {
                if (result.getStatus() == ITestResult.FAILURE) {
                    Path traceFolder = Paths.get(ReportManager.getExecutionFolder(), "Traces");
                    Files.createDirectories(traceFolder);
                    Path tracePath = traceFolder.resolve(testName + "_" + timestamp + "_trace.zip");
                    activeContext.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
                    log.info("Failure Playwright trace saved: {}", tracePath);
                } else {
                    activeContext.tracing().stop();
                }
            }
        } catch (Exception e) {
            log.error("Error while stopping Playwright trace: {}", e.getMessage(), e);
        } finally {
            try {
                DriverFactory.quitDriver();
            } finally {
                PageManager pm = pageManagerThread.get();
                if (pm != null) {
                    pm.context.clearAll();
                }
                pageManagerThread.remove();
                page = null;
                pages = null;
                context = null;
                log.info("========== Test Execution Completed ==========");
            }
        }
    }
}
