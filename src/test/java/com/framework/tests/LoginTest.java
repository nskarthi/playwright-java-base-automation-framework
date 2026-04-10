package com.framework.tests;

import com.framework.core.BaseTest;
import com.framework.core.BasePage;
import com.framework.pages.LoginPage;
import com.framework.utils.TestDataProvider;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(description = "Verify successful login with valid credentials", dataProvider = "jsonDataProvider", dataProviderClass = TestDataProvider.class)
    public void validLoginTest(Map<String, String> testData) {
        String env = com.framework.utils.ConfigReader.getProperty("env").toLowerCase();
        String url = com.framework.utils.ConfigReader.getProperty(env + ".url");

        String validUser = testData.get("username");
        String validPass = testData.get("password");

        // Initialize Page
        LoginPage loginPage = new LoginPage();
        
        // Execute Test Flow
        loginPage.login(url, validUser, validPass);
        
        // Assertion: We should be redirected, e.g., URL contains inventory
        Assert.assertTrue(BasePage.getPage().url().contains("inventory"), "URL did not contain inventory after login");
    }

    @Test(description = "Verify login failure with invalid credentials", dataProvider = "jsonDataProvider", dataProviderClass = TestDataProvider.class)
    public void invalidLoginTest(Map<String, String> testData) {
        String env = com.framework.utils.ConfigReader.getProperty("env").toLowerCase();
        String url = com.framework.utils.ConfigReader.getProperty(env + ".url");

        String invalidUser = testData.get("username");
        String invalidPass = testData.get("password");

        LoginPage loginPage = new LoginPage();
        loginPage.login(url, invalidUser, invalidPass);

        String error = loginPage.getErrorMessage();
        Assert.assertTrue(error.contains("Epic sadface"), "Error message was incorrect");
        
        // Intentional failure to showcase screenshot on failure:
        // Assert.fail("Failing intentionally to capture screenshot");
    }
}
