package com.juniverse.graphics.examples.enums;

import com.juniverse.graphics.enums.BgiColor;

import static com.juniverse.graphics.api.Bgi.floodFill;
import static com.juniverse.graphics.api.Bgi.rectangle;

/**
 * Segments of the display. Coordinates are relative to the corner of the
 * digit; the fill starts 2 pixels inside the top-left
 * corner, same as in the original.
 */
public enum Segment {
    /** Top horizontal segment. */
    A(0, 0, 60, 15),
    /** Upper right vertical segment. */
    B(65, 20, 80, 80),
    /** Lower right vertical segment. */
    C(65, 105, 80, 165),
    /** Bottom horizontal segment. */
    D(0, 170, 60, 185),
    /** Lower left vertical segment. */
    E(-20, 105, -5, 165),
    /** Upper left vertical segment. */
    F(-20, 20, -5, 80),
    /** Middle horizontal segment. */
    G(0, 85, 60, 100);

    /** Distance from the top-left corner to the flood fill seed. */
    private static final int SEED_OFFSET = 2;

    /** Left edge, relative to the digit corner. */
    private final int left;
    /** Top edge, relative to the digit corner. */
    private final int top;
    /** Right edge, relative to the digit corner. */
    private final int right;
    /** Bottom edge, relative to the digit corner. */
    private final int bottom;

    /**
     * Creates a new {@code Segment}.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    Segment(int left, int top, int right, int bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    /**
     * Draws the outline and fills it with the current fill style.
     *
     * @param originX horizontal coordinate of the digit corner
     * @param originY vertical coordinate of the digit corner
     * @param outline color of the outline that bounds the fill
     */
    public void draw(int originX, int originY, BgiColor outline) {
        rectangle(originX + left, originY + top, originX + right, originY + bottom);
        floodFill(originX + left + SEED_OFFSET, originY + top + SEED_OFFSET, outline);
    }
}
