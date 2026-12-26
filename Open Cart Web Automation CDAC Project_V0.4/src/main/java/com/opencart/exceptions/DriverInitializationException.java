package com.opencart.exceptions;

/**
 * Thrown when Playwright or the target browser fails to initialize or close cleanly.
 */
public class DriverInitializationException extends FrameworkException {

    private static final long serialVersionUID = 1L;

    public DriverInitializationException(String message) {
        super(message);
    }

    public DriverInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
