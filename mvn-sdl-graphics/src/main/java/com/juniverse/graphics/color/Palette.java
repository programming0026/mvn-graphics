package com.juniverse.graphics.color;

import com.juniverse.graphics.enums.BgiColor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 16-entry palette that translates BGI color codes to ARGB values.
 * <p>
 * Its only responsibility is the conversion between color codes
 * ({@link ColorCode}) and ARGB pixels, plus allowing the entries to be
 * redefined (equivalent to {@code setpalette}, {@code setrgbpalette}, etc.).
 */
public final class Palette {

    /** Number of palette entries (equivalent to {@code getpalettesize()}). */
    public static final int SIZE = BgiColor.MAX_COLOR + 1;

    /** Entries. */
    private final int[] entries = new int[SIZE];

    /** Creates a palette initialized with the default colors. */
    public Palette() {
        reset();
    }

    /** Restores the default VGA colors. */
    public void reset() {
        for (BgiColor color : BgiColor.values()) {
            entries[color.code()] = color.defaultRgb();
        }
    }

    /**
     * Converts a color code (BGI or RGB) to an opaque ARGB pixel.
     *
     * @param colorCode BGI color index or encoded RGB color
     * @return the opaque pixel
     */
    public int toArgb(int colorCode) {
        int rgb = ColorCode.isBgiColor(colorCode) ? entries[colorCode] : colorCode & ColorCode.RGB_MASK;
        return ColorCode.OPAQUE | rgb;
    }

    /**
     * Converts an ARGB pixel to the color code that represents it: if it matches
     * a palette entry its index is returned; otherwise
     * the RGB code ({@code 0x03RRGGBB}) is returned.
     *
     * @param argb opaque ARGB pixel
     * @return the color code
     */
    public int toColorCode(int argb) {
        int rgb = argb & ColorCode.RGB_MASK;
        for (int index = 0; index < SIZE; index++) {
            if (entries[index] == rgb) {
                return index;
            }
        }
        return ColorCode.RGB_FLAG | rgb;
    }

    /**
     * Returns the 0xRRGGBB value of a color code.
     *
     * @param colorCode BGI color index or encoded RGB color
     * @return the value as 0xRRGGBB
     */
    public int toRgb(int colorCode) {
        return toArgb(colorCode) & ColorCode.RGB_MASK;
    }

    /**
     * Assigns to entry {@code index} the color given by {@code colorCode}
     * (equivalent to {@code setpalette}).
     *
     * @param index position, starting at 0
     * @param colorCode BGI color index or encoded RGB color
     */
    public void setEntry(int index, int colorCode) {
        checkIndex(index);
        int rgb = ColorCode.isBgiColor(colorCode)
                ? BgiColor.fromCode(colorCode).defaultRgb()
                : colorCode & ColorCode.RGB_MASK;
        entries[index] = rgb;
    }

    /**
     * Assigns an RGB value to an entry (equivalent to {@code setrgbpalette}).
     *
     * @param index position, starting at 0
     * @param red red component
     * @param green green component
     * @param blue blue component
     */
    public void setRgb(int index, int red, int green, int blue) {
        checkIndex(index);
        entries[index] = ColorCode.rgb(red, green, blue) & ColorCode.RGB_MASK;
    }

    /**
     * Copy of the current entries in 0xRRGGBB format (equivalent to {@code getpalette}).
     *
     * @return the entries as 0xRRGGBB values
     */
    public int[] entries() {
        return entries.clone();
    }

    /**
     * Replaces all entries (equivalent to {@code setallpalette}).
     *
     * @param rgbEntries new entries as 0xRRGGBB values
     */
    public void setAll(int[] rgbEntries) {
        if (rgbEntries.length != SIZE) {
            throw new IllegalArgumentException("Palette must have " + SIZE + " entries");
        }
        for (int i = 0; i < SIZE; i++) {
            entries[i] = rgbEntries[i] & ColorCode.RGB_MASK;
        }
    }

    /**
     * Computes how the pixels already drawn have to be repainted after the palette changed. The
     * pixels keep their color index, so the ones that had a changed entry show its new color. A
     * color that two entries shared is left alone: the pages store colors, not indices, so
     * repainting it would also change the pixels of the other entry.
     *
     * @param before entries of the palette before the change, as given by {@link #entries()}
     * @return new ARGB color for each old ARGB color that has to be repainted
     */
    public Map<Integer, Integer> repaintsSince(int[] before) {
        Map<Integer, Integer> repaints = new HashMap<>();
        for (int i = 0; i < before.length; i++) {
            if (before[i] != entries[i] && occurrences(before, before[i]) == 1) {
                repaints.putIfAbsent(ColorCode.OPAQUE | before[i], ColorCode.OPAQUE | entries[i]);
            }
        }
        return repaints;
    }

    /**
     * Counts how many entries have a color.
     *
     * @param values values to search
     * @param rgb color as 0xRRGGBB
     * @return the number of entries
     */
    private static long occurrences(int[] values, int rgb) {
        return Arrays.stream(values).filter(value -> value == rgb).count();
    }

    /**
     * Default entries (equivalent to {@code getdefaultpalette}).
     *
     * @return the entries as 0xRRGGBB values
     */
    public static int[] defaultEntries() {
        return Arrays.stream(BgiColor.values()).mapToInt(BgiColor::defaultRgb).toArray();
    }

    /**
     * Rejects an index outside the palette.
     *
     * @param index position, starting at 0
     */
    private static void checkIndex(int index) {
        if (index < 0 || index >= SIZE) {
            throw new IllegalArgumentException("Palette index out of range: " + index);
        }
    }
}
