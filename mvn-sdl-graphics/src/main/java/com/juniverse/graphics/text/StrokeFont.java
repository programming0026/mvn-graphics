package com.juniverse.graphics.text;

/**
 * Immutable stroke (vector) font: every glyph is a list of line segments.
 * <p>
 * Coordinates are measured from the top-left corner of the character cell, with
 * {@code y} growing downwards, exactly as stored by SDL_bgi.
 */
public final class StrokeFont {

    /** Character code of the first glyph (the space). */
    public static final int FIRST_CODE = 32;

    /** Height. */
    private final int height;
    /** Segments. */
    private final int[][] segments;
    /** Advances. */
    private final int[] advances;

    /**
     * @param height   nominal height of the font in font units
     * @param segments per glyph, flat array {@code x1,y1,x2,y2,...}
     * @param advances per glyph, horizontal advance in font units
     */
    public StrokeFont(int height, int[][] segments, int[] advances) {
        if (height <= 0 || segments.length != advances.length) {
            throw new IllegalArgumentException("Inconsistent stroke font");
        }
        this.height = height;
        this.segments = segments.clone();
        this.advances = advances.clone();
    }

    /**
     * Nominal height in font units.
     *
     * @return the height
     */
    public int height() {
        return height;
    }

    /**
     * Number of glyphs, starting at {@link #FIRST_CODE}.
     *
     * @return the number
     */
    public int glyphCount() {
        return segments.length;
    }

    /**
     * Whether the font has a glyph for the character code.
     *
     * @param code numeric code
     * @return {@code true} if there is
     */
    public boolean hasGlyph(int code) {
        int index = code - FIRST_CODE;
        return index >= 0 && index < segments.length;
    }

    /**
     * Flat segments {@code x1,y1,x2,y2,...} of a glyph (not a copy: do not modify).
     *
     * @param code numeric code
     * @return the segments
     */
    public int[] segments(int code) {
        return segments[code - FIRST_CODE];
    }

    /**
     * Horizontal advance of a glyph in font units.
     *
     * @param code numeric code
     * @return the advance in font units
     */
    public int advance(int code) {
        return advances[code - FIRST_CODE];
    }
}
