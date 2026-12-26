package com.opencart.utils;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.microsoft.playwright.Page;
import com.opencart.driver.DriverManager;
import com.opencart.reports.ReportManager;

/**
 * Captures full-page Playwright screenshots into the active execution folder.
 */
public class ScreenshotUtils {

    public static String captureScreenshot(String testName) {
        Page page = DriverManager.getPage();
        if (page == null) {
            return null;
        }

        try {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String safeTestName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");

            File screenshotFolder = new File(ReportManager.getScreenshotFolder());
            if (!screenshotFolder.exists()) {
                screenshotFolder.mkdirs();
            }

            File destination = new File(screenshotFolder, safeTestName + "_" + timestamp + ".png");

            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(Paths.get(destination.getAbsolutePath()))
                    .setFullPage(true));

            return destination.getAbsolutePath();
        } catch (RuntimeException e) {
            Log.warn("Screenshot capture failed: " + e.getMessage());
            return null;
        }
    }
}
