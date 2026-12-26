package com.opencart.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import com.opencart.exceptions.ConfigurationException;

/**
 * Reads browser, URL, wait, and execution settings from config.properties,
 * allowing JVM system properties (-Dkey=value) to override file values.
 */
public class ConfigReader {

    private static final String CONFIG_PATH = "src/test/resources/config/config.properties";
    private static final Properties properties = new Properties();

    static {
        try (FileInputStream file = new FileInputStream(CONFIG_PATH)) {
            properties.load(file);
        } catch (IOException e) {
            throw new ConfigurationException("Failed to load configuration file: " + CONFIG_PATH, e);
        }
    }

    public static String getProperty(String key) {
        if (key == null || key.isBlank()) {
            throw new ConfigurationException("Configuration key must not be blank");
        }
        String sysOverride = System.getProperty(key);
        if (sysOverride != null && !sysOverride.isBlank()) {
            return sysOverride.trim();
        }
        String value = properties.getProperty(key);
        if (value == null) {
            throw new ConfigurationException("Missing required configuration key: '" + key + "'");
        }
        return value.trim();
    }

    public static int getInt(String key) {
        String value = getProperty(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException(
                    "Configuration key '" + key + "' must be an integer, found: '" + value + "'", e);
        }
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(getProperty(key));
    }
}
