package com.juniverse.graphics.enums;

/**
 * The 16 standard Borland BGI colors.
 * <p>
 * The ordinal value of each constant matches the original numeric code
 * (BLACK = 0 ... WHITE = 15), so {@link #code()} can be used in
 * any method that receives a color code.
 */
public enum BgiColor {
    /** Black color. */
    BLACK(0x000000),
    /** Blue color. */
    BLUE(0x0000A8),
    /** Green color. */
    GREEN(0x00A800),
    /** Cyan color. */
    CYAN(0x00A8A8),
    /** Red color. */
    RED(0xA80000),
    /** Magenta color. */
    MAGENTA(0xA800A8),
    /** Brown color. */
    BROWN(0xA85400),
    /** Light gray color. */
    LIGHT_GRAY(0xA8A8A8),
    /** Dark gray color. */
    DARK_GRAY(0x545454),
    /** Light blue color. */
    LIGHT_BLUE(0x5454FC),
    /** Light green color. */
    LIGHT_GREEN(0x54FC54),
    /** Light cyan color. */
    LIGHT_CYAN(0x54FCFC),
    /** Light red color. */
    LIGHT_RED(0xFC5454),
    /** Light magenta color. */
    LIGHT_MAGENTA(0xFC54FC),
    /** Yellow color. */
    YELLOW(0xFCFC54),
    /** White color. */
    WHITE(0xFFFFFF);

    /** Maximum BGI color index (equivalent to MAXCOLORS). */
    public static final int MAX_COLOR = 15;

    /** Default RGB. */
    private final int defaultRgb;

    /**
     * Creates a new {@code BgiColor}.
     *
     * @param defaultRgb the default RGB
     */
    BgiColor(int defaultRgb) {
        this.defaultRgb = defaultRgb;
    }

    /**
     * BGI numeric code of the color (0..15).
     *
     * @return the code
     */
    public int code() {
        return ordinal();
    }

    /**
     * Default RGB value in 0xRRGGBB format (VGA palette).
     *
     * @return the value as 0xRRGGBB
     */
    public int defaultRgb() {
        return defaultRgb;
    }

    /**
     * Gets the BGI color from its code.
     *
     * @throws IllegalArgumentException if the code is not between 0 and 15
     * @param code numeric code
     * @return the value
     */
    public static BgiColor fromCode(int code) {
        if (code < 0 || code > MAX_COLOR) {
            throw new IllegalArgumentException("Invalid BGI color code: " + code);
        }
        return values()[code];
    }
}
