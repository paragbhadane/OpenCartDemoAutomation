package com.opencart.exceptions;

/**
 * Base runtime exception for all automation framework errors (configuration,
 * driver startup, test data loading, and UI element interactions).
 */
public class FrameworkException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
