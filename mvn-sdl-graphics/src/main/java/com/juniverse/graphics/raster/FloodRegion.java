package com.juniverse.graphics.raster;

import com.juniverse.graphics.dto.RectDto;

import java.util.BitSet;

/** Search state of a flood fill: canvas limits and already visited pixels. */
public final class FloodRegion {

    /** Canvas being filled. */
    private final Canvas canvas;
    /** Color that stops the fill. */
    private final int borderArgb;
    /** Area where drawing is allowed. */
    private final RectDto bounds;
    /** Pixels per row of the visited set. */
    private final int stride;
    /** Pixels already filled. */
    private final BitSet visited = new BitSet();

    /**
     * Creates an empty search state.
     *
     * @param canvas     canvas being filled
     * @param borderArgb color that stops the fill
     */
    public FloodRegion(Canvas canvas, int borderArgb) {
        this.canvas = canvas;
        this.borderArgb = borderArgb;
        this.bounds = canvas.drawableBounds();
        this.stride = bounds.width();
    }

    /**
     * Tells whether a pixel still has to be filled.
     *
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @return {@code true} if it is drawable, not visited and not border
     */
    public boolean isCandidate(int x, int y) {
        return canvas.isDrawable(x, y)
                && !visited.get(index(x, y))
                && canvas.read(x, y) != borderArgb;
    }

    /**
     * Marks a horizontal span as filled.
     *
     * @param y     row of the span
     * @param left  first column
     * @param right last column, inclusive
     */
    public void markVisited(int y, int left, int right) {
        visited.set(index(left, y), index(right, y) + 1);
    }

    /**
     * Position of a point in the region arrays.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @return the position
     */
    private int index(int x, int y) {
        return (y - bounds.top()) * stride + (x - bounds.left());
    }
}
