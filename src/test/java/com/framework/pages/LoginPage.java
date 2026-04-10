package com.framework.pages;

import com.framework.core.BasePage;

public class LoginPage extends BasePage {

    // Locators
    private String usernameInput = "#user-name";
    private String passwordInput = "#password";
    private String loginButton = "#login-button";
    private String errorMessage = "[data-test='error']";

    // Actions
    public void navigateTo(String url) {
        navigateToUrl(url);
    }

    public void enterUsername(String username) {
        enterText(usernameInput, username);
    }

    public void enterPassword(String password) {
        enterText(passwordInput, password);
    }

    public void clickLogin() {
        clickElement(loginButton);
    }

    public String getErrorMessage() {
        return getElementText(errorMessage);
    }

    public void login(String url, String username, String password) {
        navigateToUrl(url);
        enterText(usernameInput, username);
        enterText(passwordInput, password);
        clickElement(loginButton);
    }
}
