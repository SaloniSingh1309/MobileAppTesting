package com.mobiletest.utils;

import com.mobiletest.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads config.properties from the classpath.
 * System properties override file values, enabling Jenkins parameter injection:
 *   -Dplatform=android -DdeviceName="Pixel 6"
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties props = new Properties();

    static {
        try (InputStream is = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream(AppConstants.CONFIG_FILE)) {

            if (is == null) {
                log.warn("config.properties not found on classpath; relying on system properties.");
            } else {
                props.load(is);
                log.info("config.properties loaded successfully.");
            }
        } catch (IOException e) {
            log.error("Failed to load config.properties: {}", e.getMessage());
        }
    }

    private ConfigReader() {}

    /** Returns system property if set, otherwise falls back to config.properties value. */
    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) return sysProp;
        String fileProp = props.getProperty(key);
        if (fileProp == null) log.warn("Property '{}' not found in config or system properties.", key);
        return fileProp;
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        try { return Integer.parseInt(get(key)); }
        catch (Exception e) { return defaultValue; }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String v = get(key);
        return (v != null) ? Boolean.parseBoolean(v) : defaultValue;
    }

    // ── Convenience accessors ─────────────────────────────────────────────

    public static String getPlatform()        { return get("platform", "android"); }
    public static String getDeviceName()      { return get("deviceName", "emulator-5554"); }
    public static String getPlatformVersion() { return get("platformVersion", "13.0"); }
    public static String getAppPath()         { return get("appPath", ""); }
    public static String getAppPackage()      { return get("appPackage", ""); }
    public static String getAppActivity()     { return get("appActivity", ""); }
    public static String getBundleId()        { return get("bundleId", ""); }
    public static String getUdid()            { return get("udid", ""); }
    public static String getAppiumServer()    { return get("appiumServer", "http://127.0.0.1:4723"); }
    public static String getJiraBaseUrl()     { return get("jira.baseUrl", ""); }
    public static String getJiraToken()       { return get("jira.token", ""); }
    public static String getJiraUserEmail()   { return get("jira.userEmail", ""); }
}
