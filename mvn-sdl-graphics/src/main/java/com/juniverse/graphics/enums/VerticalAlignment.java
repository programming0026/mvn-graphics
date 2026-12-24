package com.juniverse.graphics.enums;

/**
 * Vertical text justification (BOTTOM_TEXT, VCENTER_TEXT, TOP_TEXT).
 * <p>
 * The order of the constants respects the BGI numeric codes.
 */
public enum VerticalAlignment {
    /** Bottom justification. */
    BOTTOM,
    /** Center justification. */
    CENTER,
    /** Top justification. */
    TOP;

    /**
     * Offset to apply to the origin for a text of height {@code height}.
     *
     * @param height height in pixels
     * @return the offset
     */
    public int offset(int height) {
        return switch (this) {
            case TOP -> 0;
            case CENTER -> -height / 2;
            case BOTTOM -> -height;
        };
    }
}
