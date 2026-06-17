package com.mobiletest.base;

import com.mobiletest.constants.AppConstants;
import com.mobiletest.enums.Platform;
import com.mobiletest.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Manages AppiumDriver lifecycle.
 * ThreadLocal ensures parallel test execution safety.
 */
public class BaseDriver {

    private static final Logger log = LogManager.getLogger(BaseDriver.class);
    private static final ThreadLocal<AppiumDriver> driverThread = new ThreadLocal<>();

    private BaseDriver() {}

    // ── Driver access ─────────────────────────────────────────────────────

    public static AppiumDriver getDriver() {
        return driverThread.get();
    }

    // ── Initialise ────────────────────────────────────────────────────────

    public static void initDriver() {
        Platform platform = Platform.fromString(ConfigReader.getPlatform());
        log.info("Initialising {} driver ...", platform);

        AppiumDriver driver = (platform == Platform.IOS)
                ? createIOSDriver()
                : createAndroidDriver();

        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(AppConstants.IMPLICIT_WAIT));

        driverThread.set(driver);
        log.info("Driver initialised: {}", driver.getSessionId());
    }

    // ── Android ───────────────────────────────────────────────────────────

    private static AndroidDriver createAndroidDriver() {
        UiAutomator2Options opts = new UiAutomator2Options();
        opts.setPlatformName(AppConstants.ANDROID_PLATFORM_NAME);
        opts.setAutomationName(AppConstants.ANDROID_AUTOMATION_NAME);
        opts.setDeviceName(ConfigReader.getDeviceName());
        opts.setPlatformVersion(ConfigReader.getPlatformVersion());

        String appPath = ConfigReader.getAppPath();
        if (appPath != null && !appPath.isBlank()) {
            opts.setApp(appPath);
        } else {
            opts.setAppPackage(ConfigReader.getAppPackage());
            opts.setAppActivity(ConfigReader.getAppActivity());
        }

        opts.setNoReset(false);
        opts.setFullReset(false);
        opts.setNewCommandTimeout(Duration.ofSeconds(120));
        opts.setAutoGrantPermissions(true);

        try {
            log.info("Connecting to Appium server: {}", ConfigReader.getAppiumServer());
            return new AndroidDriver(new URL(ConfigReader.getAppiumServer()), opts);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + ConfigReader.getAppiumServer(), e);
        }
    }

    // ── iOS ───────────────────────────────────────────────────────────────

    private static IOSDriver createIOSDriver() {
        XCUITestOptions opts = new XCUITestOptions();
        opts.setPlatformName(AppConstants.IOS_PLATFORM_NAME);
        opts.setAutomationName(AppConstants.IOS_AUTOMATION_NAME);
        opts.setDeviceName(ConfigReader.getDeviceName());
        opts.setPlatformVersion(ConfigReader.getPlatformVersion());

        String udid = ConfigReader.getUdid();
        if (udid != null && !udid.isBlank()) opts.setUdid(udid);

        String bundleId = ConfigReader.getBundleId();
        if (bundleId != null && !bundleId.isBlank()) opts.setBundleId(bundleId);

        String appPath = ConfigReader.getAppPath();
        if (appPath != null && !appPath.isBlank()) opts.setApp(appPath);

        opts.setNewCommandTimeout(Duration.ofSeconds(120));
        opts.setAutoAcceptAlerts(true);

        try {
            return new IOSDriver(new URL(ConfigReader.getAppiumServer()), opts);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + ConfigReader.getAppiumServer(), e);
        }
    }

    // ── Quit ──────────────────────────────────────────────────────────────

    public static void quitDriver() {
        AppiumDriver driver = driverThread.get();
        if (driver != null) {
            log.info("Quitting driver session: {}", driver.getSessionId());
            driver.quit();
            driverThread.remove();
        }
    }
}
