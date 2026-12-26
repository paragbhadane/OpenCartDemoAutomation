package com.opencart.enums;

import com.opencart.exceptions.ConfigurationException;

/**
 * Supported Playwright browser configurations.
 */
public enum BrowserType {
    CHROME("chrome", true),
    EDGE("msedge", true),
    CHROMIUM("chromium", true),
    FIREFOX("firefox", false),
    WEBKIT("webkit", false);

    private final String channelOrEngine;
    private final boolean chromiumBased;

    BrowserType(String channelOrEngine, boolean chromiumBased) {
        this.channelOrEngine = channelOrEngine;
        this.chromiumBased = chromiumBased;
    }

    public String getChannelOrEngine() {
        return channelOrEngine;
    }

    public boolean isChromiumBased() {
        return chromiumBased;
    }

    public static BrowserType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Browser name must not be blank");
        }
        String normalized = value.trim().toLowerCase();
        return switch (normalized) {
            case "chrome" -> CHROME;
            case "edge", "msedge" -> EDGE;
            case "chromium" -> CHROMIUM;
            case "firefox" -> FIREFOX;
            case "webkit" -> WEBKIT;
            default -> throw new ConfigurationException("Unsupported browser: " + value);
        };
    }
}
