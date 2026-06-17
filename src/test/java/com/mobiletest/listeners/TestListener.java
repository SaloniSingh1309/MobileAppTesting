package com.mobiletest.listeners;

import com.mobiletest.utils.ExtentReportManager;
import com.mobiletest.utils.JiraUtils;
import com.mobiletest.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener that:
 *   - Creates an Extent test node per test method
 *   - Logs PASS / FAIL / SKIP status with screenshots
 *   - Auto-creates Jira bugs on failure
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    // ── Suite ─────────────────────────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        log.info("====== Suite starting: {} ======", context.getName());
        ExtentReportManager.setup();
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("====== Suite finished: {} ======", context.getName());
        ExtentReportManager.flush();
    }

    // ── Test ──────────────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        String testName   = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        log.info("------ Test started: {} ------", testName);
        ExtentReportManager.createTest(testName,
                description != null ? description : testName);
        ExtentReportManager.logInfo("Started on: " + new java.util.Date());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info("PASS: {}", testName);
        ExtentReportManager.logPass("Test PASSED: " + testName);
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String error    = result.getThrowable() != null
                ? result.getThrowable().getMessage() : "Unknown error";

        log.error("FAIL: {} | Error: {}", testName, error);

        // Screenshot
        String screenshotPath = ScreenshotUtils.capture(testName);
        if (!screenshotPath.isEmpty()) {
            ExtentReportManager.attachScreenshot(screenshotPath);
        }

        ExtentReportManager.logFail("Test FAILED: " + testName + "\nReason: " + error);

        // Auto-create Jira bug
        String issueKey = JiraUtils.createBug(testName, error, screenshotPath);
        if (!issueKey.isEmpty()) {
            ExtentReportManager.logInfo("Jira bug created: " + issueKey);
        }

        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.warn("SKIP: {}", testName);
        ExtentReportManager.logSkip("Test SKIPPED: " + testName);
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        onTestFailure(result);
    }
}
