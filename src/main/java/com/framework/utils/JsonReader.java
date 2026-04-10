package com.framework.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public class JsonReader {
    public static JsonNode readJsonFile(String filePath) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readTree(new File(filePath));
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to read JSON file: " + filePath);
        }
    }

    public static Object[][] getTestData(String filePath, String testCaseName) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode rootNode = mapper.readTree(new File(filePath));

            if (!rootNode.isArray()) {
                return new Object[0][0]; // Failsafe if JSON isn't formatted as an array
            }

            // 1. Scan array to count how many datasets belong to our calling method
            int matchCount = 0;
            for (JsonNode node : rootNode) {
                if (node.has("testCaseId") && node.get("testCaseId").asText().equals(testCaseName)) {
                    matchCount++;
                }
            }

            // 2. Initialize a 2D Array compatible with TestNG @DataProvider
            Object[][] data = new Object[matchCount][1];
            int index = 0;
            
            // 3. Extract JSON object values and convert them into Java Maps
            for (JsonNode node : rootNode) {
                if (node.has("testCaseId") && node.get("testCaseId").asText().equals(testCaseName)) {
                    Map<String, String> map = mapper.convertValue(node, new TypeReference<Map<String, String>>(){});
                    data[index][0] = map;
                    index++;
                }
            }
            return data;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to read test data for: " + testCaseName);
        }
    }
}
