package com.juniverse.graphics.enums;

/**
 * Horizontal text justification (LEFT_TEXT, CENTER_TEXT, RIGHT_TEXT).
 */
public enum HorizontalAlignment {
    /** Left justification. */
    LEFT,
    /** Center justification. */
    CENTER,
    /** Right justification. */
    RIGHT;

    /**
     * Offset to apply to the origin for a text of width {@code width}.
     *
     * @param width width in pixels
     * @return the offset
     */
    public int offset(int width) {
        return switch (this) {
            case LEFT -> 0;
            case CENTER -> -width / 2;
            case RIGHT -> -width;
        };
    }
}
