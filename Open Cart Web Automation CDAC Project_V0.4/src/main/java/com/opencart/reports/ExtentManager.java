package com.opencart.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.opencart.config.ConfigReader;

/**
 * Manages thread-safe ExtentReports and ExtentSparkReporter lifecycle.
 */
public class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(ReportManager.getReportPath());
            spark.config().setDocumentTitle("OpenCart Automation Report");
            spark.config().setReportName("OpenCart Playwright Execution Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Framework", "Playwright Automation");
            extent.setSystemInfo("Application", "OpenCart 4.x");
            extent.setSystemInfo("Language", "Java");
            extent.setSystemInfo("Test Runner", "TestNG");
            extent.setSystemInfo("Environment", ConfigReader.getProperty("environment"));
            extent.setSystemInfo("Base URL", ConfigReader.getProperty("url"));
        }
        return extent;
    }

    public static void setTest(ExtentTest test) {
        extentTest.set(test);
    }

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    public static void unload() {
        extentTest.remove();
    }

    public static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }
}
