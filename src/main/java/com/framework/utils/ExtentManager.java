package com.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

public class ExtentManager {
    private static ExtentReports extent;

    public static synchronized ExtentReports createInstance() {
        if (extent == null) {
            String reportPath = System.getProperty("user.dir") + "/reports/";
            File reportDir = new File(reportPath);
            if (!reportDir.exists()) {
                reportDir.mkdir();
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath + "ExtentReport.html");
            sparkReporter.config().setDocumentTitle("Playwright Automation Report");
            sparkReporter.config().setReportName("Test Execution Results");
            sparkReporter.config().setTheme(Theme.STANDARD);

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Framework", "Playwright Java POM");
            extent.setSystemInfo("Author", "Test Automation Engineer");
        }
        return extent;
    }
}
