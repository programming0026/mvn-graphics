package com.juniverse.graphics.exception;

/**
 * A stroke font resource is missing or has an unexpected format.
 */
public class FontLoadException extends RuntimeException {

    public FontLoadException(String message) {
        super(message);
    }

    public FontLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
