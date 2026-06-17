package com.mobiletest.pages;

import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

/**
 * Page Object for the Home / Dashboard screen.
 */
public class HomePage extends BasePage {

    private static final Logger log = LogManager.getLogger(HomePage.class);

    // ── Locators ──────────────────────────────────────────────────────────
    private final By homeTitle      = AppiumBy.accessibilityId("home_title");
    private final By profileIcon    = AppiumBy.accessibilityId("profile_icon");
    private final By searchBar      = AppiumBy.accessibilityId("search_bar");
    private final By notificationBell = AppiumBy.accessibilityId("notification_bell");
    private final By menuButton     = AppiumBy.accessibilityId("hamburger_menu");
    private final By logoutOption   = AppiumBy.accessibilityId("logout_option");
    private final By itemList       = AppiumBy.accessibilityId("item_list");

    // ── Actions ───────────────────────────────────────────────────────────

    public ProfilePage tapProfileIcon() {
        log.info("Navigating to Profile");
        click(profileIcon);
        return new ProfilePage();
    }

    public HomePage searchFor(String query) {
        log.info("Searching for: {}", query);
        click(searchBar);
        type(searchBar, query);
        hideKeyboard();
        return this;
    }

    public HomePage tapNotifications() {
        log.info("Tapping notification bell");
        click(notificationBell);
        return this;
    }

    public void logout() {
        log.info("Logging out from home");
        click(menuButton);
        click(logoutOption);
    }

    // ── Assertions ────────────────────────────────────────────────────────

    public boolean isHomePageDisplayed() {
        return isDisplayed(homeTitle);
    }

    public String getHomeTitle() {
        return getText(homeTitle);
    }

    public int getItemCount() {
        return findAll(itemList).size();
    }
}
