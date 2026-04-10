package com.framework.core;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

/**
 * Factory pattern isolating the messy switch logic of browser initialization.
 * Makes abstracting proxy configurations and mobile simulations drastically cleaner!
 */
public class BrowserFactory {
    
    public static Browser createBrowser(Playwright playwright, String browserName, boolean headless) {
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(headless);

        switch (browserName.toLowerCase()) {
            case "firefox":
                return playwright.firefox().launch(launchOptions);
            case "webkit":
                return playwright.webkit().launch(launchOptions);
            case "chromium":
            case "chrome":
            default:
                return playwright.chromium().launch(launchOptions);
        }
    }
}
