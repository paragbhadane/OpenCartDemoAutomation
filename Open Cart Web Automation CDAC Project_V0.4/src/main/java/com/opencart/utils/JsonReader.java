package com.opencart.utils;

import java.io.InputStream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencart.exceptions.TestDataException;

/**
 * Reads structured JSON test data files from classpath testdata/.
 */
public class JsonReader {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static JsonNode readJson(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new TestDataException("JSON file name must not be blank");
        }
        try (InputStream input = JsonReader.class
                .getClassLoader()
                .getResourceAsStream("testdata/" + fileName)) {

            if (input == null) {
                throw new TestDataException("Test data JSON file not found: testdata/" + fileName);
            }
            return mapper.readTree(input);
        } catch (TestDataException e) {
            throw e;
        } catch (Exception e) {
            throw new TestDataException("Failed to read JSON test data: " + fileName, e);
        }
    }
}
