package com.mobiletest.constants;

/**
 * Central constants used across the framework.
 * Update values to match your app under test.
 */
public class AppConstants {

    private AppConstants() { /* utility class */ }

    // ── Timeouts ───────────────────────────────────────────────────────────
    public static final int IMPLICIT_WAIT      = 10;   // seconds
    public static final int EXPLICIT_WAIT      = 20;   // seconds
    public static final int PAGE_LOAD_TIMEOUT  = 30;   // seconds
    public static final int SCRIPT_TIMEOUT     = 15;   // seconds
    public static final int APPIUM_SERVER_WAIT = 60;   // seconds

    // ── Paths ─────────────────────────────────────────────────────────────
    public static final String REPORTS_PATH       = System.getProperty("user.dir") + "/reports/";
    public static final String SCREENSHOTS_PATH   = System.getProperty("user.dir") + "/screenshots/";
    public static final String LOGS_PATH          = System.getProperty("user.dir") + "/logs/";
    public static final String CONFIG_FILE        = "config.properties";

    // ── Extent Report ─────────────────────────────────────────────────────
    public static final String EXTENT_REPORT_NAME  = "Mobile_Test_Report";
    public static final String EXTENT_REPORT_TITLE = "Mobile Automation Test Report";

    // ── Jira ──────────────────────────────────────────────────────────────
    public static final String JIRA_PROJECT_KEY   = "MTF";   // your Jira project key
    public static final String JIRA_ISSUE_TYPE    = "Bug";

    // ── Platform ──────────────────────────────────────────────────────────
    public static final String ANDROID = "android";
    public static final String IOS     = "ios";

    // ── Android Caps ──────────────────────────────────────────────────────
    public static final String ANDROID_AUTOMATION_NAME = "UiAutomator2";
    public static final String ANDROID_PLATFORM_NAME  = "Android";

    // ── iOS Caps ──────────────────────────────────────────────────────────
    public static final String IOS_AUTOMATION_NAME = "XCUITest";
    public static final String IOS_PLATFORM_NAME   = "iOS";

    // ── Test Data ─────────────────────────────────────────────────────────
    public static final String VALID_USERNAME   = "testuser@example.com";
    public static final String VALID_PASSWORD   = "Test@1234";
    public static final String INVALID_USERNAME = "invalid@example.com";
    public static final String INVALID_PASSWORD = "WrongPass";
}
