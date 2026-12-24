package com.juniverse.graphics.dto;

import java.util.Objects;

/**
 * Parameters to create a native window.
 *
 * @param width  width of the client area in pixels
 * @param height height of the client area in pixels
 * @param title  window title
 * @param left   horizontal position on screen, or {@link #CENTERED}
 * @param top    vertical position on screen, or {@link #CENTERED}
 */
public record DisplaySpecDto(int width, int height, String title, int left, int top) {

    /** Position value that centers the window on the screen. */
    public static final int CENTERED = Integer.MIN_VALUE;

    /** Rejects empty sizes and a missing title. */
    public DisplaySpecDto {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid window size: " + width + "x" + height);
        }
        Objects.requireNonNull(title, "Title must not be null");
    }

    /**
     * Creates the parameters of a window centered on the screen.
     *
     * @param width  width of the client area in pixels
     * @param height height of the client area in pixels
     * @param title  window title
     * @return the parameters
     */
    public static DisplaySpecDto centeredOnScreen(int width, int height, String title) {
        return new DisplaySpecDto(width, height, title, CENTERED, CENTERED);
    }
}
