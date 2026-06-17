package com.mobiletest.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.mobiletest.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread-safe Extent Reports manager.
 * Call setup() once in @BeforeSuite and flush() once in @AfterSuite.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ExtentReportManager() {}

    // ── Lifecycle ─────────────────────────────────────────────────────────

    public static synchronized void setup() {
        new File(AppConstants.REPORTS_PATH).mkdirs();

        String timestamp  = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportFile = AppConstants.REPORTS_PATH + AppConstants.EXTENT_REPORT_NAME
                + "_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportFile);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle(AppConstants.EXTENT_REPORT_TITLE);
        spark.config().setReportName(AppConstants.EXTENT_REPORT_NAME);
        spark.config().setTimeStampFormat("dd-MM-yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("OS",           System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("Platform",     ConfigReader.getPlatform());
        extent.setSystemInfo("Device",       ConfigReader.getDeviceName());
        extent.setSystemInfo("Environment",  "QA");
        extent.setSystemInfo("Tester",       System.getProperty("user.name"));

        log.info("Extent Report initialised at: {}", reportFile);
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
            log.info("Extent Report flushed.");
        }
    }

    // ── Test node ─────────────────────────────────────────────────────────

    public static void createTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        testThread.set(test);
        log.debug("Extent test created: {}", testName);
    }

    public static ExtentTest getTest() {
        return testThread.get();
    }

    public static void removeTest() {
        testThread.remove();
    }

    // ── Logging shortcuts ─────────────────────────────────────────────────

    public static void logInfo(String message) {
        if (getTest() != null) getTest().info(message);
    }

    public static void logPass(String message) {
        log.info("PASS: {}", message);
        if (getTest() != null) getTest().pass(message);
    }

    public static void logFail(String message) {
        log.error("FAIL: {}", message);
        if (getTest() != null) getTest().fail(message);
    }

    public static void logSkip(String message) {
        log.warn("SKIP: {}", message);
        if (getTest() != null) getTest().skip(message);
    }

    public static void logWarning(String message) {
        log.warn("WARN: {}", message);
        if (getTest() != null) getTest().warning(message);
    }

    public static void attachScreenshot(String screenshotPath) {
        if (getTest() != null) {
            try {
                getTest().addScreenCaptureFromPath(screenshotPath);
            } catch (Exception e) {
                log.error("Failed to attach screenshot: {}", e.getMessage());
            }
        }
    }
}
