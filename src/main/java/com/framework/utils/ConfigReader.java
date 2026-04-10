package com.framework.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Acts as the central nervous system for environment routing.
 * Loads properties from an external file and provides priority override capability.
 */
public class ConfigReader {
    private static Properties properties;

    static {
        try {
            // Dynamically build path to ensure it works across different OS
            String path = System.getProperty("user.dir") + "/src/main/resources/config.properties";
            FileInputStream input = new FileInputStream(path);
            properties = new Properties();
            properties.load(input); // Cache properties in memory natively
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Configuration file not found at " + System.getProperty("user.dir") + "/src/main/resources/config.properties");
        }
    }

    public static String getProperty(String key) {
        // 1. Check command line arguments first (e.g., mvn test -Denv=uat -DdefaultBrowser=firefox)
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) {
            return sysProp;
        }
        
        // 2. Fallback to config.properties if not provided in CLI
        return properties.getProperty(key);
    }
}
