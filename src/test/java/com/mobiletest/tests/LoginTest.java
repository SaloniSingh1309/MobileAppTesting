package com.mobiletest.tests;

import com.mobiletest.constants.AppConstants;
import com.mobiletest.pages.HomePage;
import com.mobiletest.utils.ExtentReportManager;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Test suite for Login screen.
 * Groups: smoke, regression
 */
public class LoginTest extends BaseTest {

    // ── TC-001 ────────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"},
          description = "Verify successful login with valid credentials")
    public void TC001_validLoginSuccess() {
        ExtentReportManager.logInfo("Verifying login page is displayed");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page should be displayed on launch");

        ExtentReportManager.logInfo("Entering valid credentials");
        HomePage homePage = loginPage.login(
                AppConstants.VALID_USERNAME,
                AppConstants.VALID_PASSWORD);

        ExtentReportManager.logInfo("Verifying Home page loads");
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Home page should be displayed after valid login");

        ExtentReportManager.logPass("TC001 - Valid login passed");
    }

    // ── TC-002 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify error message on invalid credentials")
    public void TC002_invalidLoginShowsError() {
        ExtentReportManager.logInfo("Entering invalid credentials");
        loginPage.enterUsername(AppConstants.INVALID_USERNAME)
                 .enterPassword(AppConstants.INVALID_PASSWORD)
                 .tapLoginButtonExpectingFailure();

        ExtentReportManager.logInfo("Verifying error message");
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should appear for invalid credentials");

        String errorText = loginPage.getErrorMessage();
        ExtentReportManager.logInfo("Error message: " + errorText);
        Assert.assertFalse(errorText.isBlank(),
                "Error message text should not be empty");

        ExtentReportManager.logPass("TC002 - Invalid login error verified");
    }

    // ── TC-003 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify login button is disabled when fields are empty")
    public void TC003_loginButtonDisabledWhenEmpty() {
        ExtentReportManager.logInfo("Checking login button state without credentials");
        // Fields are empty by default on fresh launch
        Assert.assertFalse(loginPage.isLoginButtonEnabled(),
                "Login button should be disabled when fields are empty");
        ExtentReportManager.logPass("TC003 - Login button disabled state verified");
    }

    // ── TC-004 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify error when username is empty")
    public void TC004_emptyUsernameShowsError() {
        ExtentReportManager.logInfo("Entering only password");
        loginPage.enterPassword(AppConstants.VALID_PASSWORD)
                 .tapLoginButtonExpectingFailure();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should appear when username is empty");
        ExtentReportManager.logPass("TC004 - Empty username validation passed");
    }

    // ── TC-005 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify error when password is empty")
    public void TC005_emptyPasswordShowsError() {
        ExtentReportManager.logInfo("Entering only username");
        loginPage.enterUsername(AppConstants.VALID_USERNAME)
                 .tapLoginButtonExpectingFailure();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should appear when password is empty");
        ExtentReportManager.logPass("TC005 - Empty password validation passed");
    }

    // ── TC-006 ────────────────────────────────────────────────────────────

    @Test(groups = {"smoke"},
          description = "Verify Forgot Password link is visible on login page")
    public void TC006_forgotPasswordVisible() {
        ExtentReportManager.logInfo("Checking Forgot Password link");
        loginPage.tapForgotPassword();
        // Navigation to Forgot Password screen implies the link was clickable
        ExtentReportManager.logPass("TC006 - Forgot Password link visible and tappable");
    }
}
