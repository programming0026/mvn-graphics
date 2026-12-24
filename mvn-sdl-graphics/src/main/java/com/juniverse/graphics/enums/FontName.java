package com.juniverse.graphics.enums;

import com.juniverse.graphics.text.AwtGlyphRasterizer;
import com.juniverse.graphics.text.StrokeGlyphRasterizer;
import com.juniverse.graphics.util.Constants;

import java.awt.Font;
import java.util.Arrays;

/**
 * BGI fonts ({@code font_names}).
 * <p>
 * {@link #DEFAULT} is the 8x8 bitmap font. {@link #USER} stands for the installed user fonts. The ten Borland stroke
 * fonts (.CHR) are drawn by {@link StrokeGlyphRasterizer} from the SDL_bgi tables.
 * Their Java logical font ({@link #family()}) is only the fallback of
 * {@link AwtGlyphRasterizer}.
 */
public enum FontName {
    /** Default font. */
    DEFAULT(Font.MONOSPACED, Font.BOLD, 8, null, 0, null),
    /** Triplex font. */
    TRIPLEX(Font.SERIF, Font.PLAIN, 8, "trip", 31, new int[] {18, 20, 23, 31, 41, 51, 62, 77, 93, 124}),
    /** Small font. */
    SMALL(Font.SANS_SERIF, Font.PLAIN, 6, "litt", 9, new int[] {5, 6, 6, 9, 12, 15, 18, 22, 27, 36}),
    /** Sans serif font. */
    SANS_SERIF(Font.SANS_SERIF, Font.PLAIN, 8, "sans", 32, new int[] {19, 21, 24, 32, 42, 53, 64, 80, 96, 128}),
    /** Gothic font. */
    GOTHIC(Font.SERIF, Font.BOLD, 8, "goth", 32, new int[] {19, 21, 24, 32, 42, 53, 64, 80, 96, 128}),
    /** Script font. */
    SCRIPT(Font.SERIF, Font.ITALIC, 8, "scri", 37, new int[] {22, 24, 27, 37, 49, 61, 74, 92, 111, 148}),
    /** Simplex font. */
    SIMPLEX(Font.SANS_SERIF, Font.PLAIN, 8, "simp", 35, new int[] {21, 23, 26, 35, 46, 58, 70, 87, 105, 140}),
    /** Triplex script font. */
    TRIPLEX_SCRIPT(Font.SERIF, Font.BOLD | Font.ITALIC, 8, "tscr", 31,
            new int[] {18, 20, 23, 31, 41, 51, 62, 77, 93, 124}),
    /** Complex font. */
    COMPLEX(Font.SERIF, Font.PLAIN, 8, "lcom", 35, new int[] {21, 23, 26, 35, 46, 58, 70, 87, 105, 140}),
    /** European font. */
    EUROPEAN(Font.SANS_SERIF, Font.BOLD, 8, "euro", 55, new int[] {33, 36, 41, 55, 73, 91, 110, 137, 165, 220}),
    /** Bold font. */
    BOLD(Font.SANS_SERIF, Font.BOLD, 8, "bold", 60, new int[] {36, 40, 45, 60, 80, 100, 120, 150, 180, 240}),
    /** Marker for the fonts installed with {@code installuserfont}; its code is {@code LAST_SPEC_FONT}. */
    USER(Font.SANS_SERIF, Font.PLAIN, 8, null, 0, null);

    /** Family. */
    private final String family;
    /** Style. */
    private final int style;
    /** Base size. */
    private final int baseSize;
    /** Resource name. */
    private final String resourceName;
    /** Native height. */
    private final int nativeHeight;
    /** Size heights. */
    private final int[] sizeHeights;

    /**
     * Creates a new {@code FontName}.
     *
     * @param family the family
     * @param style line style
     * @param baseSize the base size
     * @param resourceName the resource name
     * @param nativeHeight the native height
     * @param sizeHeights the size heights
     */
    FontName(String family, int style, int baseSize, String resourceName, int nativeHeight,
                     int[] sizeHeights) {
        this.family = family;
        this.style = style;
        this.baseSize = baseSize;
        this.resourceName = resourceName;
        this.nativeHeight = nativeHeight;
        this.sizeHeights = sizeHeights;
    }

    /**
     * Java logical font family.
     *
     * @return the family
     */
    public String family() {
        return family;
    }

    /**
     * AWT style ({@link Font#PLAIN}, {@link Font#BOLD}, ...).
     *
     * @return the style
     */
    public int style() {
        return style;
    }

    /**
     * Size in pixels for a scale factor of 1.
     *
     * @return the size
     */
    public int baseSize() {
        return baseSize;
    }

    /**
     * Whether the font is one of the bundled Borland stroke fonts.
     *
     * @return {@code true} if it is
     */
    public boolean isStroke() {
        return resourceName != null;
    }

    /**
     * Name of the bundled SDL_bgi table ({@code /fonts/<name>.h}); null if not a stroke font.
     *
     * @return the name, or {@code null}
     */
    public String resourceName() {
        return resourceName;
    }

    /**
     * Height in font units of the stroke font table (the magnification-1 height).
     *
     * @return the height
     */
    public int nativeHeight() {
        return nativeHeight;
    }

    /**
     * Text height in pixels for a BGI character size (1..10), as in Turbo C. For
     * the stroke fonts only.
     *
     * @param charSize character size
     * @return the height in pixels
     */
    public int heightForCharSize(int charSize) {
        if (!isStroke()) {
            throw new IllegalStateException(Constants.NOT_STROKE_FONT_MESSAGE + this);
        }
        return sizeHeights[Math.max(1, Math.min(sizeHeights.length, charSize)) - 1];
    }

    /**
     * The 11 fonts of BGI ({@code DEFAULT_FONT} .. {@code BOLD_FONT}), without {@link #USER}.
     *
     * @return the fonts
     */
    public static FontName[] bgiFonts() {
        return Arrays.copyOf(values(), USER.ordinal());
    }

    /**
     * Whether the font is one installed at run time ({@link #USER}).
     *
     * @return {@code true} if it is
     */
    public boolean isUser() {
        return this == USER;
    }

    /**
     * Gets the font from its BGI numeric code (user fonts, from {@link #USER} up, give {@link #USER}).
     *
     * @param code numeric code
     * @return the value
     */
    public static FontName fromCode(int code) {
        if (code >= USER.ordinal()) {
            return USER;
        }
        if (code < 0 || code >= values().length) {
            throw new IllegalArgumentException(Constants.INVALID_FONT_MESSAGE + code);
        }
        return values()[code];
    }
}
