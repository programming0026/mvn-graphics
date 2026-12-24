package com.juniverse.graphics.raster;

import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.Map;

/**
 * In-memory drawing page: an array of ARGB pixels.
 * <p>
 * It is the equivalent of each of the in-memory "device contexts" that
 * WinBGI used for double/multiple pages. It knows nothing about windows or
 * SDL: it only stores pixels.
 */
public final class FrameBuffer {

    /** Width. */
    private final int width;
    /** Height. */
    private final int height;
    /** Pixels. */
    private final int[] pixels;

    /**
     * Creates a new {@code FrameBuffer}.
     *
     * @param width width in pixels
     * @param height height in pixels
     */
    public FrameBuffer(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid dimensions: " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
    }

    /**
     * Width.
     *
     * @return the width
     */
    public int width() {
        return width;
    }

    /**
     * Height in pixels.
     *
     * @return the height
     */
    public int height() {
        return height;
    }

    /**
     * Tells whether the absolute coordinate is inside the page.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @return {@code true} if it is
     */
    public boolean contains(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    /**
     * Reads an ARGB pixel. The coordinate must be inside the page.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @return the pixel
     */
    public int get(int x, int y) {
        return pixels[y * width + x];
    }

    /**
     * Writes an ARGB pixel. The coordinate must be inside the page.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param argb opaque ARGB pixel
     */
    public void set(int x, int y, int argb) {
        pixels[y * width + x] = argb;
    }

    /**
     * Replaces colors: every pixel equal to a key of the map takes the value of that key.
     *
     * @param replacements colors to replace, from old to new
     */
    public void replaceColors(Map<Integer, Integer> replacements) {
        for (int i = 0; i < pixels.length; i++) {
            Integer replacement = replacements.get(pixels[i]);
            if (replacement != null) {
                pixels[i] = replacement;
            }
        }
    }

    /**
     * Fills the whole page with a color.
     *
     * @param argb opaque ARGB pixel
     */
    public void fill(int argb) {
        Arrays.fill(pixels, argb);
    }

    /**
     * Copies the content of another page of the same dimensions.
     *
     * @param other other page
     */
    public void copyFrom(FrameBuffer other) {
        if (other.width != width || other.height != height) {
            throw new IllegalArgumentException("Pages have different dimensions");
        }
        System.arraycopy(other.pixels, 0, pixels, 0, pixels.length);
    }

    /**
     * Copies the common area with another page of any size, anchored at the
     * top-left corner (used when the page size changes).
     *
     * @param other other page
     */
    public void copyOverlapFrom(FrameBuffer other) {
        int copyWidth = Math.min(width, other.width);
        int copyHeight = Math.min(height, other.height);
        for (int y = 0; y < copyHeight; y++) {
            System.arraycopy(other.pixels, y * other.width, pixels, y * width, copyWidth);
        }
    }

    /**
     * Dumps the pixels into a buffer (for example, texture memory).
     * The target buffer must have capacity for {@code width * height} integers.
     *
     * @param target destination of the data
     */
    public void copyTo(IntBuffer target) {
        copyTo(target, width, height);
    }

    /**
     * Dumps only the given top-left region (for example, the visible
     * part of a page larger than the window). The target buffer must
     * have capacity for {@code regionWidth * regionHeight} integers.
     *
     * @param target destination of the data
     * @param regionWidth width of the region
     * @param regionHeight height of the region
     */
    public void copyTo(IntBuffer target, int regionWidth, int regionHeight) {
        if (regionWidth > width || regionHeight > height) {
            throw new IllegalArgumentException("Region exceeds the page size");
        }
        target.clear();
        if (regionWidth == width) {
            target.put(pixels, 0, width * regionHeight);
        } else {
            for (int y = 0; y < regionHeight; y++) {
                target.put(pixels, y * width, regionWidth);
            }
        }
        target.flip();
    }
}
