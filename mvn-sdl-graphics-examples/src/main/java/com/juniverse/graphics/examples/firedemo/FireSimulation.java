package com.juniverse.graphics.examples.firedemo;

import com.juniverse.graphics.image.BgiImage;
import java.util.Random;

/**
 * Fire simulation: equivalent to the video memory of mode 13h,
 * where each byte is a palette index ("heat").
 */
public final class FireSimulation {

    /** Width. */
    public static final int WIDTH = 640;
    /** Height. */
    public static final int HEIGHT = 480;

    /** First row that is recomputed (the ones above stay black). */
    private static final int FIRST_ROW = 60;
    /** Hidden row (off screen) where the sparks are born. */
    private static final int SOURCE_ROW = HEIGHT;
    /** Spark heat. */
    private static final int SPARK_HEAT = 160;

    /** Left margin. */
    private static final int LEFT_MARGIN = 2;
    /** Stride. */
    private static final int STRIDE = WIDTH + 6;
    /** Rows. */
    private static final int ROWS = HEIGHT + 4;

    /** Heat. */
    private final int[] heat = new int[STRIDE * ROWS];
    /** Random. */
    private final Random random;

    /**
     * Creates a new {@code FireSimulation}.
     *
     * @param random the random
     */
    public FireSimulation(Random random) {
        this.random = random;
    }

    /**
     * Advances one frame, with the same algorithm as the original: each
     * 2x2 block takes the average of its neighbors below minus 1, so
     * that the heat rises and cools; in the hidden bottom row
     * sparks appear at random.
     */
    public void step() {
        for (int x = 0; x <= WIDTH; x += 2) {
            int y = FIRST_ROW;
            do {
                int c = (heat(x, y) + heat(x + 2, y) + heat(x - 2, y) + heat(x + 2, y + 2)) / 4;
                if (c != 0) {
                    c--;
                }
                setBlock(x, y - 2, c);
                y += 2;
            } while (y < SOURCE_ROW + 2);
            setHeat(x, SOURCE_ROW, random.nextInt(2) * SPARK_HEAT);
        }
    }

    /**
     * Converts the visible heat (320x200) into an image using the palette.
     *
     * @param palette colors of the simulation
     * @return the image
     */
    public BgiImage render(int[] palette) {
        int[] pixels = new int[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                pixels[y * WIDTH + x] = palette[Math.min(heat(x, y), palette.length - 1)];
            }
        }
        return new BgiImage(WIDTH, HEIGHT, pixels);
    }

    /**
     * Writes a 2x2 block (equivalent to the two poke() calls of the original).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param value value to use
     */
    private void setBlock(int x, int y, int value) {
        setHeat(x, y, value);
        setHeat(x + 1, y, value);
        setHeat(x, y + 1, value);
        setHeat(x + 1, y + 1, value);
    }

    /**
     * Reads the heat of a cell.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @return the heat value
     */
    private int heat(int x, int y) {
        return heat[y * STRIDE + x + LEFT_MARGIN];
    }

    /**
     * Sets the heat.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param value value to use
     */
    private void setHeat(int x, int y, int value) {
        heat[y * STRIDE + x + LEFT_MARGIN] = value;
    }
}
