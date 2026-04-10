package com.framework.utils;

import org.testng.annotations.DataProvider;
import java.lang.reflect.Method;

public class TestDataProvider {

    /**
     * Generic DataProvider utilized by all tests.
     * It uses Java Reflection (Method) to automatically resolve what test is running it!
     */
    @DataProvider(name = "jsonDataProvider")
    public static Object[][] jsonDataProvider(Method method) {
        String testName = method.getName();
        String className = method.getDeclaringClass().getSimpleName();
        
        // Dynamically resolve data file based on the test class name (e.g. LoginTestData.json)
        String filePath = System.getProperty("user.dir") + "/src/test/resources/testdata/" + className + "Data.json";
        return JsonReader.getTestData(filePath, testName);
    }
}
