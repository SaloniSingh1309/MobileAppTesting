package com.mobiletest.tests;

import com.mobiletest.constants.AppConstants;
import com.mobiletest.pages.HomePage;
import com.mobiletest.pages.ProfilePage;
import com.mobiletest.utils.ExtentReportManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test suite for User Profile screen.
 * Pre-condition: user is logged in and navigated to Profile.
 */
public class ProfileTest extends BaseTest {

    private ProfilePage profilePage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void navigateToProfile() {
        ExtentReportManager.logInfo("Pre-condition: login and navigate to Profile");
        HomePage homePage = loginPage.login(
                AppConstants.VALID_USERNAME,
                AppConstants.VALID_PASSWORD);
        profilePage = homePage.tapProfileIcon();
    }

    // ── TC-201 ────────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"},
          description = "Verify profile page is displayed")
    public void TC201_profilePageDisplayed() {
        Assert.assertTrue(profilePage.isProfilePageDisplayed(),
                "Profile page should be displayed after tapping profile icon");
        ExtentReportManager.logPass("TC201 - Profile page displayed");
    }

    // ── TC-202 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify avatar image is displayed on profile")
    public void TC202_avatarDisplayed() {
        Assert.assertTrue(profilePage.isAvatarDisplayed(),
                "User avatar/profile picture should be visible");
        ExtentReportManager.logPass("TC202 - Avatar displayed");
    }

    // ── TC-203 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify user email is displayed on profile")
    public void TC203_emailDisplayed() {
        String email = profilePage.getEmail();
        ExtentReportManager.logInfo("Email displayed: " + email);
        Assert.assertFalse(email.isBlank(),
                "User email should be displayed on profile");
        Assert.assertTrue(email.contains("@"),
                "Email should contain '@' symbol");
        ExtentReportManager.logPass("TC203 - Email displayed: " + email);
    }

    // ── TC-204 ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"},
          description = "Verify display name can be edited and saved")
    public void TC204_editDisplayName() {
        String newName = "AutoTest User";
        ExtentReportManager.logInfo("Editing display name to: " + newName);

        profilePage.tapEditProfile()
                   .updateDisplayName(newName)
                   .tapSave();

        ExtentReportManager.logInfo("Verifying updated name");
        String updated = profilePage.getDisplayName();
        Assert.assertEquals(updated, newName,
                "Display name should be updated to: " + newName);
        ExtentReportManager.logPass("TC204 - Display name updated: " + updated);
    }

    // ── TC-205 ────────────────────────────────────────────────────────────

    @Test(groups = {"smoke"},
          description = "Verify back navigation from profile to home")
    public void TC205_backNavigationToHome() {
        ExtentReportManager.logInfo("Tapping back from Profile");
        HomePage homePage = profilePage.tapBack();

        Assert.assertTrue(homePage.isHomePageDisplayed(),
                "Should navigate back to Home page from Profile");
        ExtentReportManager.logPass("TC205 - Back navigation from Profile works");
    }
}
