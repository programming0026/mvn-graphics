package com.juniverse.graphics.enums;

/**
 * Standard BGI line styles ({@code line_styles}).
 * <p>
 * Each style is described by a 16-bit pattern: a bit set to 1 draws the
 * pixel and a bit set to 0 skips it. The most significant bit corresponds to the
 * first pixel of the line.
 */
public enum LineStyle {
    /** Solid line style. */
    SOLID(0xFFFF),
    /** Dotted line style. */
    DOTTED(0xCCCC),
    /** Center line style. */
    CENTER(0xFC78),
    /** Dashed line style. */
    DASHED(0xF8F8),
    /** Pattern defined by the user through {@code setlinestyle}. */
    USER_BIT(0x0000);

    /** Pattern. */
    private final int pattern;

    /**
     * Creates a new {@code LineStyle}.
     *
     * @param pattern fill pattern
     */
    LineStyle(int pattern) {
        this.pattern = pattern;
    }

    /**
     * Predefined 16-bit pattern of the style.
     *
     * @return the pattern
     */
    public int pattern() {
        return pattern;
    }

    /**
     * Gets the style from its BGI numeric code.
     *
     * @param code numeric code
     * @return the value
     */
    public static LineStyle fromCode(int code) {
        if (code < 0 || code >= values().length) {
            throw new IllegalArgumentException("Invalid line style: " + code);
        }
        return values()[code];
    }
}
