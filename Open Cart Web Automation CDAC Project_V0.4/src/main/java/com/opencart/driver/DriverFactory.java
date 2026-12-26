package com.opencart.driver;

import java.util.Collections;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.opencart.enums.BrowserType;
import com.opencart.exceptions.DriverInitializationException;

/**
 * Creates and disposes Playwright Browser instances based on configuration.
 */
public class DriverFactory {

    public static Browser createDriver(String browserName, String headLess) {
        Playwright playwright = null;
        try {
            BrowserType browserType = BrowserType.fromString(browserName);
            boolean isHeadless = Boolean.parseBoolean(headLess);

            playwright = Playwright.create();
            DriverManager.setPlaywright(playwright);

            LaunchOptions options = new LaunchOptions().setHeadless(isHeadless);
            if (browserType.isChromiumBased() && !isHeadless) {
                options.setArgs(Collections.singletonList("--start-maximized"));
            }

            return switch (browserType) {
                case CHROME, EDGE -> {
                    options.setChannel(browserType.getChannelOrEngine());
                    yield playwright.chromium().launch(options);
                }
                case CHROMIUM -> playwright.chromium().launch(options);
                case FIREFOX -> playwright.firefox().launch(options);
                case WEBKIT -> playwright.webkit().launch(options);
            };
        } catch (PlaywrightException e) {
            cleanupOnFailure(playwright);
            throw new DriverInitializationException(
                    "Failed to launch Playwright browser '" + browserName + "'", e);
        } catch (RuntimeException e) {
            cleanupOnFailure(playwright);
            throw e;
        }
    }

    private static void cleanupOnFailure(Playwright playwright) {
        if (playwright != null) {
            try {
                playwright.close();
            } catch (RuntimeException ignored) {
                // Best-effort cleanup after launch failure
            }
        }
        DriverManager.unload();
    }

    public static void quitDriver() {
        try {
            if (DriverManager.getBrowserContext() != null) {
                DriverManager.getBrowserContext().close();
            }
            if (DriverManager.getBrowser() != null) {
                DriverManager.getBrowser().close();
            }
            if (DriverManager.getPlaywright() != null) {
                DriverManager.getPlaywright().close();
            }
        } catch (PlaywrightException e) {
            throw new DriverInitializationException("Failed while closing Playwright resources", e);
        } finally {
            DriverManager.unload();
        }
    }
}
