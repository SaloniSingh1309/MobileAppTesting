package com.mobiletest.tests;

import com.mobiletest.constants.AppConstants;
import com.mobiletest.pages.HomePage;
import com.mobiletest.utils.ExtentReportManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test suite for Home / Dashboard screen.
 * Pre-condition: user is already logged in.
 */
public class HomeTest extends BaseTest {

    private HomePage homePage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginFirst() {
        ExtentReportManager.logInfo("Pre-condition: logging in before Home tests");
        homePage = loginPage.login(
                AppConstants.VALID_USERNAME,
                AppConstants.VALID_PASSWORD);
    }

    // ── TC-101 ────────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"},
          description = "Verify home page loads after login")
    public void TC101_homePageLoadsAfterLogin() {
        ExtentReportManager.logInfo("Verifying Home page is displayed");
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Home page should be displayed after login");
        ExtentReportManager.logPass("TC101 - Home page displayed");
    }

    // ── TC-102 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify home page title is correct")
    public void TC102_homeTitleIsCorrect() {
        String title = homePage.getHomeTitle();
        ExtentReportManager.logInfo("Home title: " + title);
        Assert.assertFalse(title.isBlank(), "Home page title should not be blank");
        ExtentReportManager.logPass("TC102 - Home title verified: " + title);
    }

    // ── TC-103 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify item list is not empty on home page")
    public void TC103_itemListNotEmpty() {
        int count = homePage.getItemCount();
        ExtentReportManager.logInfo("Item count on home page: " + count);
        Assert.assertTrue(count > 0,
                "Home page should display at least one item");
        ExtentReportManager.logPass("TC103 - Item list count verified: " + count);
    }

    // ── TC-104 ────────────────────────────────────────────────────────────

    @Test(groups = {"smoke"},
          description = "Verify search bar is functional")
    public void TC104_searchBarFunctional() {
        ExtentReportManager.logInfo("Searching for 'test'");
        homePage.searchFor("test");
        // Verifying the search doesn't crash the app (no assertion on results needed here)
        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "App should remain stable after search");
        ExtentReportManager.logPass("TC104 - Search bar works without crash");
    }

    // ── TC-105 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify logout from Home works and returns to Login")
    public void TC105_logoutReturnsToLogin() {
        ExtentReportManager.logInfo("Logging out");
        homePage.logout();
        ExtentReportManager.logInfo("Verifying Login page reappears");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page should be shown after logout");
        ExtentReportManager.logPass("TC105 - Logout verified");
    }
}
