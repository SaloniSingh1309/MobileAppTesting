package com.mobiletest.pages;

import com.mobiletest.base.BaseDriver;
import com.mobiletest.constants.AppConstants;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Parent of every Page Object.
 * Contains all reusable interaction helpers.
 */
public class BasePage {

    protected final AppiumDriver driver;
    protected final WebDriverWait wait;
    private static final Logger log = LogManager.getLogger(BasePage.class);

    public BasePage() {
        this.driver = BaseDriver.getDriver();
        this.wait   = new WebDriverWait(driver,
                Duration.ofSeconds(AppConstants.EXPLICIT_WAIT));
    }

    // ── Wait helpers ──────────────────────────────────────────────────────

    protected WebElement waitForVisible(By locator) {
        log.debug("Waiting for element visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        log.debug("Waiting for element clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    // ── Click ─────────────────────────────────────────────────────────────

    protected void click(By locator) {
        log.debug("Clicking: {}", locator);
        waitForClickable(locator).click();
    }

    // ── Type ──────────────────────────────────────────────────────────────

    protected void type(By locator, String text) {
        log.debug("Typing '{}' into: {}", text, locator);
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    // ── Read ──────────────────────────────────────────────────────────────

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected String getAttribute(By locator, String attribute) {
        return waitForVisible(locator).getAttribute(attribute);
    }

    // ── State checks ──────────────────────────────────────────────────────

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        try {
            return driver.findElement(locator).isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    // ── Scroll ────────────────────────────────────────────────────────────

    protected void scrollDown() {
        Dimension size = driver.manage().window().getSize();
        int startX  = size.width  / 2;
        int startY  = (int) (size.height * 0.80);
        int endY    = (int) (size.height * 0.20);

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("mobile: scroll", new java.util.HashMap<String, Object>() {{
            put("direction", "down");
        }});
        log.debug("Scrolled down");
    }

    protected void scrollToText(String text) {
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().text(\"" + text + "\"))"));
        log.debug("Scrolled to text: {}", text);
    }

    // ── Keyboard ──────────────────────────────────────────────────────────

    protected void hideKeyboard() {
        try { driver.executeScript("mobile: hideKeyboard"); }
        catch (Exception e) { log.debug("Keyboard not visible or hide failed"); }
    }

    // ── App lifecycle ─────────────────────────────────────────────────────

    protected void backgroundApp(int seconds) {
    	driver.executeScript("mobile: backgroundApp",
    	        java.util.Map.of("seconds", seconds));
    }

    // ── Pause ─────────────────────────────────────────────────────────────

    protected void pause(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
