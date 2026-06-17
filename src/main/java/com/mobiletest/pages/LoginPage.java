package com.mobiletest.pages;

import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

/**
 * Page Object for the Login screen.
 * Locators use accessibility IDs (update for your actual app).
 */
public class LoginPage extends BasePage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);

    // ── Locators ──────────────────────────────────────────────────────────
    private final By usernameField  = AppiumBy.accessibilityId("username_field");
    private final By passwordField  = AppiumBy.accessibilityId("password_field");
    private final By loginButton    = AppiumBy.accessibilityId("login_button");
    private final By errorMessage   = AppiumBy.accessibilityId("error_message");
    private final By forgotPassword = AppiumBy.accessibilityId("forgot_password_link");
    private final By signUpLink     = AppiumBy.accessibilityId("signup_link");
    private final By loginLogo      = AppiumBy.accessibilityId("app_logo");

    // ── Actions ───────────────────────────────────────────────────────────

    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        type(usernameField, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        log.info("Entering password");
        type(passwordField, password);
        return this;
    }

    public HomePage tapLoginButton() {
        log.info("Tapping login button");
        hideKeyboard();
        click(loginButton);
        return new HomePage();
    }

    public LoginPage tapLoginButtonExpectingFailure() {
        log.info("Tapping login button (expecting failure)");
        hideKeyboard();
        click(loginButton);
        return this;
    }

    public void tapForgotPassword() {
        log.info("Tapping Forgot Password");
        click(forgotPassword);
    }

    public void tapSignUp() {
        log.info("Tapping Sign Up link");
        click(signUpLink);
    }

    // ── Composed actions ──────────────────────────────────────────────────

    public HomePage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return tapLoginButton();
    }

    // ── Assertions ────────────────────────────────────────────────────────

    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginLogo);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isLoginButtonEnabled() {
        return isEnabled(loginButton);
    }
}
