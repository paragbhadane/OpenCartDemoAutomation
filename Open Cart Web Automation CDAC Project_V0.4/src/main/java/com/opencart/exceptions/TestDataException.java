package com.opencart.exceptions;

/**
 * Thrown when Excel or JSON test data files, sheets, or fields cannot be read.
 */
public class TestDataException extends FrameworkException {

    private static final long serialVersionUID = 1L;

    public TestDataException(String message) {
        super(message);
    }

    public TestDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
