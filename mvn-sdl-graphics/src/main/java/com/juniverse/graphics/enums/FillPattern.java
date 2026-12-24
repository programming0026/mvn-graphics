package com.juniverse.graphics.enums;

import com.juniverse.graphics.style.PatternMask;

/**
 * Standard BGI fill patterns ({@code fill_styles}).
 */
public enum FillPattern {
    /** Empty fill pattern. */
    EMPTY(PatternMask.of(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)),
    /** Solid fill pattern. */
    SOLID(PatternMask.of(0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF)),
    /** Line fill pattern. */
    LINE(PatternMask.of(0xFF, 0xFF, 0x00, 0x00, 0xFF, 0xFF, 0x00, 0x00)),
    /** Light slash fill pattern. */
    LIGHT_SLASH(PatternMask.of(0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40, 0x80)),
    /** Slash fill pattern. */
    SLASH(PatternMask.of(0xE0, 0xC1, 0x83, 0x07, 0x0E, 0x1C, 0x38, 0x70)),
    /** Backslash fill pattern. */
    BACKSLASH(PatternMask.of(0xF0, 0x78, 0x3C, 0x1E, 0x0F, 0x87, 0xC3, 0xE1)),
    /** Light backslash fill pattern. */
    LIGHT_BACKSLASH(PatternMask.of(0x80, 0x40, 0x20, 0x10, 0x08, 0x04, 0x02, 0x01)),
    /** Hatch fill pattern. */
    HATCH(PatternMask.of(0xFF, 0x88, 0x88, 0x88, 0xFF, 0x88, 0x88, 0x88)),
    /** Cross hatch fill pattern. */
    CROSS_HATCH(PatternMask.of(0x81, 0x42, 0x24, 0x18, 0x18, 0x24, 0x42, 0x81)),
    /** Interleave fill pattern. */
    INTERLEAVE(PatternMask.of(0xCC, 0x33, 0xCC, 0x33, 0xCC, 0x33, 0xCC, 0x33)),
    /** Wide dot fill pattern. */
    WIDE_DOT(PatternMask.of(0x80, 0x00, 0x08, 0x00, 0x80, 0x00, 0x08, 0x00)),
    /** Close dot fill pattern. */
    CLOSE_DOT(PatternMask.of(0x88, 0x00, 0x22, 0x00, 0x88, 0x00, 0x22, 0x00)),
    /** Pattern defined by the user through {@code setfillpattern}. */
    USER(null);

    /** Mask. */
    private final PatternMask mask;

    /**
     * Creates a new {@code FillPattern}.
     *
     * @param mask the mask
     */
    FillPattern(PatternMask mask) {
        this.mask = mask;
    }

    /**
     * Predefined mask of the pattern.
     *
     * @throws IllegalStateException if requested for {@link #USER}
     * @return the mask
     */
    public PatternMask mask() {
        if (mask == null) {
            throw new IllegalStateException("The USER pattern has no predefined mask");
        }
        return mask;
    }

    /**
     * Gets the pattern from its BGI numeric code.
     *
     * @param code numeric code
     * @return the value
     */
    public static FillPattern fromCode(int code) {
        if (code < 0 || code >= values().length) {
            throw new IllegalArgumentException("Invalid fill pattern: " + code);
        }
        return values()[code];
    }
}
