package com.framework.core;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public class BaseTest {

    protected BasePage basePage;

    @Parameters({ "browser", "headless" })
    @BeforeMethod
    public void setUp(@Optional("") String browserName, @Optional("") String headless) {
        basePage = new BasePage();

        // Priority: 1. Command Line (System.getProperty) -> 2. TestNG XML -> 3.
        // config.properties
        String sysBrowser = System.getProperty("browser");
        String finalBrowser = (sysBrowser != null && !sysBrowser.isEmpty())
                ? sysBrowser
                : ((browserName != null && !browserName.isEmpty()) ? browserName
                        : com.framework.utils.ConfigReader.getProperty("defaultBrowser"));

        String sysHeadless = System.getProperty("headless");
        String finalHeadless = (sysHeadless != null && !sysHeadless.isEmpty())
                ? sysHeadless
                : ((headless != null && !headless.isEmpty()) ? headless
                        : com.framework.utils.ConfigReader.getProperty("headless"));

        // Fire up browser before the test executes
        boolean isHeadless = Boolean.parseBoolean(finalHeadless);
        basePage.initBrowser(finalBrowser, isHeadless);
    }

    @AfterMethod
    public void tearDown() {
        // Ensure graceful teardown to prevent hanging node processes
        BasePage.quitBrowser();
    }
}
