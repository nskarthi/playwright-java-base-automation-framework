package com.framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.framework.core.BasePage;
import com.framework.utils.ExtentManager;
import com.microsoft.playwright.Page;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Paths;
import java.util.Base64;

public class TestListener implements ITestListener {

    private static ExtentReports extent = ExtentManager.createInstance();
    // ThreadLocal ensures logs remain locked to their specific executing test thread
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest extentTest = extent.createTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
        test.set(extentTest);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        test.get().log(Status.PASS, "Test Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        test.get().log(Status.FAIL, result.getThrowable());
        
        try {
            Page page = BasePage.getPage();
            if (page != null) {
                // Native Playwright full-page screenshots encoded safely into Base64
                // injected natively into Extent Report for 100% clean visual forensics!
                byte[] screenshotParams = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
                String base64Image = Base64.getEncoder().encodeToString(screenshotParams);
                test.get().addScreenCaptureFromBase64String(base64Image, "Screenshot on Failure");
            }
        } catch (Exception e) {
            e.printStackTrace();
            test.get().log(Status.INFO, "Could not capture screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        test.get().log(Status.SKIP, "Test Skipped " + result.getThrowable());
    }

    @Override
    public void onStart(ITestContext context) {
        // Initialization if needed
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
