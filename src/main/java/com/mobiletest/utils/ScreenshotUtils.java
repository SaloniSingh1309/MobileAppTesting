package com.mobiletest.utils;

import com.mobiletest.base.BaseDriver;
import com.mobiletest.constants.AppConstants;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures screenshots on test failure and returns the file path.
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);

    private ScreenshotUtils() {}

    /**
     * Takes a screenshot and saves it under /screenshots/<testName>_<timestamp>.png.
     *
     * @param testName name appended to the filename
     * @return absolute path to saved screenshot, or empty string on failure
     */
    public static String capture(String testName) {
        if (BaseDriver.getDriver() == null) {
            log.warn("Driver is null; cannot take screenshot.");
            return "";
        }

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName  = testName.replaceAll("\\s+", "_") + "_" + timestamp + ".png";
        String filePath  = AppConstants.SCREENSHOTS_PATH + fileName;

        try {
            new File(AppConstants.SCREENSHOTS_PATH).mkdirs();
            File src  = ((TakesScreenshot) BaseDriver.getDriver()).getScreenshotAs(OutputType.FILE);
            File dest = new File(filePath);
            FileUtils.copyFile(src, dest);
            log.info("Screenshot saved: {}", filePath);
            return filePath;
        } catch (IOException e) {
            log.error("Screenshot capture failed: {}", e.getMessage());
            return "";
        }
    }
}
