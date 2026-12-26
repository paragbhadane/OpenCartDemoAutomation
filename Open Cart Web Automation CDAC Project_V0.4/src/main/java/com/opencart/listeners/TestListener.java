package com.opencart.listeners;

import org.apache.logging.log4j.core.config.Configurator;
import org.testng.IExecutionListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.opencart.config.ConfigReader;
import com.opencart.reports.ExtentManager;
import com.opencart.reports.ReportManager;
import com.opencart.utils.Log;
import com.opencart.utils.ScreenshotUtils;

/**
 * TestNG listener managing Log4j2 execution folder initialization, ExtentReports
 * test lifecycle, failure screenshot attachment, and report flushing.
 */
public class TestListener implements ITestListener, IExecutionListener {

    private static ExtentReports extent;

    @Override
    public void onExecutionStart() {
        ReportManager.getExecutionFolder();
        Configurator.reconfigure();
    }

    @Override
    public void onStart(ITestContext context) {
        extent = ExtentManager.getInstance();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest extentTest = ExtentManager.getInstance()
                .createTest(result.getMethod().getMethodName());
        ExtentManager.setTest(extentTest);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        try {
            ExtentTest extentTest = ExtentManager.getTest();
            if (extentTest != null) {
                extentTest.pass("Test Passed");
            }
        } finally {
            ExtentManager.unload();
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        try {
            ExtentTest extentTest = ExtentManager.getTest();
            if (extentTest == null) {
                extentTest = ExtentManager.getInstance()
                        .createTest(result.getMethod().getMethodName());
                ExtentManager.setTest(extentTest);
            }

            Throwable error = result.getThrowable();
            if (error != null) {
                Log.error(error);
                Log.info("Failure Reason: " + error.getMessage());
            } else {
                Log.error("Test failed without exception details");
            }

            if (ConfigReader.getBoolean("screenshotOnFailure")) {
                String screenshotPath = ScreenshotUtils.captureScreenshot(
                        result.getMethod().getMethodName());
                if (screenshotPath != null) {
                    try {
                        Log.error(
                                "Screenshot captured at failure",
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                    } catch (Exception e) {
                        Log.warn("Screenshot attachment failed: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            Log.error("Error while processing test failure: " + e.getMessage());
        } finally {
            ExtentManager.unload();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        try {
            ExtentTest extentTest = ExtentManager.getTest();
            if (extentTest == null) {
                extentTest = ExtentManager.getInstance()
                        .createTest(result.getMethod().getMethodName());
                ExtentManager.setTest(extentTest);
            }

            Throwable error = result.getThrowable();
            if (error != null) {
                extentTest.skip(error);
            } else {
                extentTest.skip("Test Skipped");
            }
        } finally {
            ExtentManager.unload();
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            ExtentManager.flushReport();
        }
    }
}
