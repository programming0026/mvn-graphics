package com.juniverse.graphics.exception;

/**
 * A stroke font resource is missing or has an unexpected format.
 */
public class FontLoadException extends RuntimeException {

    /**
     * Creates a new {@code FontLoadException}.
     *
     * @param message message to show
     */
    public FontLoadException(String message) {
        super(message);
    }

    /**
     * Creates a new {@code FontLoadException}.
     *
     * @param message message to show
     * @param cause the cause
     */
    public FontLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
