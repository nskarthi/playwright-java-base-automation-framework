package com.framework.core;

import com.microsoft.playwright.*;

public class BasePage {

    // ThreadLocal variables guarantee thread-safety.
    // This allows TestNG to freely run tests in parallel without browsers crashing
    // into each other.
    private static ThreadLocal<Playwright> playwright = new ThreadLocal<>();
    private static ThreadLocal<Browser> browser = new ThreadLocal<>();
    private static ThreadLocal<BrowserContext> browserContext = new ThreadLocal<>();
    private static ThreadLocal<Page> page = new ThreadLocal<>();

    public static Page getPage() {
        return page.get();
    }

    public static BrowserContext getBrowserContext() {
        return browserContext.get();
    }

    public static Browser getBrowser() {
        return browser.get();
    }

    public static Playwright getPlaywright() {
        return playwright.get();
    }

    public Page initBrowser(String browserName, boolean headless) {
        System.out.println("Initializing Playwright and launching " + browserName);

        // 1. Start the Playwright Engine
        playwright.set(Playwright.create());
        // 2. Launch the specific browser via our factory
        browser.set(BrowserFactory.createBrowser(getPlaywright(), browserName, headless));

        // 3. Create a fresh, isolated incognito context and page for this specific
        // thread
        browserContext.set(getBrowser().newContext());
        page.set(getBrowserContext().newPage());

        return getPage();
    }

    public static void quitBrowser() {
        if (getPage() != null) {
            getBrowserContext().close();
            getPage().close();
        }
        if (getBrowser() != null) {
            getBrowser().close();
        }
        if (getPlaywright() != null) {
            getPlaywright().close();
        }
    }

    // --- Action Wrapper Methods ---
    // These methods wrap native Playwright calls. This centralizes actions,
    // making it incredibly easy to inject logging (Log4j2) or universal waits in
    // the future.

    public void navigateToUrl(String url) {
        getPage().navigate(url);
    }

    public void enterText(String locator, String text) {
        // Here you can add explicit waits, logging, etc. if needed
        getPage().locator(locator).fill(text);
    }

    public void clickElement(String locator) {
        getPage().locator(locator).click();
    }

    public String getElementText(String locator) {
        return getPage().locator(locator).textContent();
    }

    // --- Synchronization Helper Methods ---

    public void waitForElementVisible(String locator) {
        getPage().locator(locator).waitFor(new com.microsoft.playwright.Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE));
    }

    public void waitForElementHidden(String locator) {
        getPage().locator(locator).waitFor(new com.microsoft.playwright.Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN));
    }
}
