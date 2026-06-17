package com.mobiletest.pages;

import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

/**
 * Page Object for the User Profile screen.
 */
public class ProfilePage extends BasePage {

    private static final Logger log = LogManager.getLogger(ProfilePage.class);

    // ── Locators ──────────────────────────────────────────────────────────
    private final By profileTitle       = AppiumBy.accessibilityId("profile_title");
    private final By displayName        = AppiumBy.accessibilityId("display_name");
    private final By emailField         = AppiumBy.accessibilityId("profile_email");
    private final By editProfileButton  = AppiumBy.accessibilityId("edit_profile_button");
    private final By saveButton         = AppiumBy.accessibilityId("save_button");
    private final By nameInputField     = AppiumBy.accessibilityId("name_input");
    private final By avatarImage        = AppiumBy.accessibilityId("avatar_image");
    private final By backButton         = AppiumBy.accessibilityId("back_button");

    // ── Actions ───────────────────────────────────────────────────────────

    public ProfilePage tapEditProfile() {
        log.info("Tapping Edit Profile button");
        click(editProfileButton);
        return this;
    }

    public ProfilePage updateDisplayName(String newName) {
        log.info("Updating display name to: {}", newName);
        type(nameInputField, newName);
        hideKeyboard();
        return this;
    }

    public ProfilePage tapSave() {
        log.info("Tapping Save");
        click(saveButton);
        return this;
    }

    public HomePage tapBack() {
        log.info("Navigating back to Home");
        click(backButton);
        return new HomePage();
    }

    // ── Assertions ────────────────────────────────────────────────────────

    public boolean isProfilePageDisplayed() {
        return isDisplayed(profileTitle);
    }

    public String getDisplayName() {
        return getText(displayName);
    }

    public String getEmail() {
        return getText(emailField);
    }

    public boolean isAvatarDisplayed() {
        return isDisplayed(avatarImage);
    }
}
