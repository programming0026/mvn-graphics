package com.juniverse.graphics.text;

import java.awt.Font;

/**
 * BGI fonts ({@code font_names}).
 * <p>
 * {@link #DEFAULT} is the 8x8 bitmap font. {@link #USER} stands for the installed user fonts. The ten Borland stroke
 * fonts (.CHR) are drawn by {@link StrokeGlyphRasterizer} from the SDL_bgi tables.
 * Their Java logical font ({@link #family()}) is only the fallback of
 * {@link AwtGlyphRasterizer}.
 */
public enum FontName {
    DEFAULT(Font.MONOSPACED, Font.BOLD, 8, null, 0, null),
    TRIPLEX(Font.SERIF, Font.PLAIN, 8, "trip", 31, new int[] {18, 20, 23, 31, 41, 51, 62, 77, 93, 124}),
    SMALL(Font.SANS_SERIF, Font.PLAIN, 6, "litt", 9, new int[] {5, 6, 6, 9, 12, 15, 18, 22, 27, 36}),
    SANS_SERIF(Font.SANS_SERIF, Font.PLAIN, 8, "sans", 32, new int[] {19, 21, 24, 32, 42, 53, 64, 80, 96, 128}),
    GOTHIC(Font.SERIF, Font.BOLD, 8, "goth", 32, new int[] {19, 21, 24, 32, 42, 53, 64, 80, 96, 128}),
    SCRIPT(Font.SERIF, Font.ITALIC, 8, "scri", 37, new int[] {22, 24, 27, 37, 49, 61, 74, 92, 111, 148}),
    SIMPLEX(Font.SANS_SERIF, Font.PLAIN, 8, "simp", 35, new int[] {21, 23, 26, 35, 46, 58, 70, 87, 105, 140}),
    TRIPLEX_SCRIPT(Font.SERIF, Font.BOLD | Font.ITALIC, 8, "tscr", 31,
            new int[] {18, 20, 23, 31, 41, 51, 62, 77, 93, 124}),
    COMPLEX(Font.SERIF, Font.PLAIN, 8, "lcom", 35, new int[] {21, 23, 26, 35, 46, 58, 70, 87, 105, 140}),
    EUROPEAN(Font.SANS_SERIF, Font.BOLD, 8, "euro", 55, new int[] {33, 36, 41, 55, 73, 91, 110, 137, 165, 220}),
    BOLD(Font.SANS_SERIF, Font.BOLD, 8, "bold", 60, new int[] {36, 40, 45, 60, 80, 100, 120, 150, 180, 240}),
    /** Marker for the fonts installed with {@code installuserfont}; its code is {@code LAST_SPEC_FONT}. */
    USER(Font.SANS_SERIF, Font.PLAIN, 8, null, 0, null);

    private final String family;
    private final int style;
    private final int baseSize;
    private final String resourceName;
    private final int nativeHeight;
    private final int[] sizeHeights;

    private FontName(String family, int style, int baseSize, String resourceName, int nativeHeight,
                     int[] sizeHeights) {
        this.family = family;
        this.style = style;
        this.baseSize = baseSize;
        this.resourceName = resourceName;
        this.nativeHeight = nativeHeight;
        this.sizeHeights = sizeHeights;
    }

    /** Java logical font family. */
    public String family() {
        return family;
    }

    /** AWT style ({@link Font#PLAIN}, {@link Font#BOLD}, ...). */
    public int style() {
        return style;
    }

    /** Size in pixels for a scale factor of 1. */
    public int baseSize() {
        return baseSize;
    }

    /** Whether the font is one of the bundled Borland stroke fonts. */
    public boolean isStroke() {
        return resourceName != null;
    }

    /** Name of the bundled SDL_bgi table ({@code /fonts/<name>.h}); null if not a stroke font. */
    public String resourceName() {
        return resourceName;
    }

    /** Height in font units of the stroke font table (the magnification-1 height). */
    public int nativeHeight() {
        return nativeHeight;
    }

    /**
     * Text height in pixels for a BGI character size (1..10), as in Turbo C. For
     * the stroke fonts only.
     */
    public int heightForCharSize(int charSize) {
        if (!isStroke()) {
            throw new IllegalStateException("Not a stroke font: " + this);
        }
        return sizeHeights[Math.max(1, Math.min(sizeHeights.length, charSize)) - 1];
    }

    /** The 11 fonts of BGI ({@code DEFAULT_FONT} .. {@code BOLD_FONT}), without {@link #USER}. */
    public static FontName[] bgiFonts() {
        return java.util.Arrays.copyOf(values(), USER.ordinal());
    }

    /** Whether the font is one installed at run time ({@link #USER}). */
    public boolean isUser() {
        return this == USER;
    }

    /** Gets the font from its BGI numeric code (user fonts, from {@link #USER} up, give {@link #USER}). */
    public static FontName fromCode(int code) {
        if (code >= USER.ordinal()) {
            return USER;
        }
        if (code < 0 || code >= values().length) {
            throw new IllegalArgumentException("Invalid font: " + code);
        }
        return values()[code];
    }
}
