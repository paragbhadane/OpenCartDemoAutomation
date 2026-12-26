package com.opencart.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.model.Media;
import com.opencart.reports.ExtentManager;

/**
 * Dual logger writing simultaneously to Log4j2 (console + file) and ExtentReports.
 */
public class Log {

    private static final Logger logger = LogManager.getLogger(Log.class);

    public static void info(String message) {
        logger.info(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.info(message);
        }
    }

    public static void error(String message) {
        logger.error(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.fail(message);
        }
    }

    public static void error(String message, Media media) {
        logger.error(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.fail(message, media);
        }
    }

    public static void error(Throwable t) {
        logger.error(t);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.fail(t);
        }
    }

    public static void warn(String message) {
        logger.warn(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.warning(message);
        }
    }

    public static void debug(String message) {
        logger.debug(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.info("[DEBUG] " + message);
        }
    }
}
