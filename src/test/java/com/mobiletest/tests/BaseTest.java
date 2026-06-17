package com.mobiletest.tests;

import com.mobiletest.base.BaseDriver;
import com.mobiletest.pages.LoginPage;
import com.mobiletest.utils.ExtentReportManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Every test class extends BaseTest.
 * Handles driver init/quit around each test method.
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    protected LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.info("Setting up driver for: {}", method.getName());
        ExtentReportManager.logInfo("Setting up driver ...");
        BaseDriver.initDriver();
        loginPage = new LoginPage();
        log.info("Driver ready.");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        log.info("Tearing down driver");
        BaseDriver.quitDriver();
    }
}
