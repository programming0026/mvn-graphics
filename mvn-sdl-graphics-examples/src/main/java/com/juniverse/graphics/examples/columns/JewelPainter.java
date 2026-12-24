package com.juniverse.graphics.examples.columns;

import com.juniverse.graphics.enums.BgiColor;
import com.juniverse.graphics.enums.FillPattern;

import static com.juniverse.graphics.api.Bgi.bar;
import static com.juniverse.graphics.api.Bgi.fillEllipse;
import static com.juniverse.graphics.api.Bgi.fillPoly;
import static com.juniverse.graphics.api.Bgi.setColor;
import static com.juniverse.graphics.api.Bgi.setFillStyle;

/**
 * Draws the jewels: a filled circle whose BGI color is the jewel kind (1..6), with a
 * big geometric shape on it (diamond, square, triangle, cross, ring, inverted triangle)
 * so that the kinds can be told apart even without relying on color.
 */
public final class JewelPainter {

    /** Radius. */
    public static final int RADIUS = 10;

    /** Shape size. */
    private static final int SHAPE_SIZE = 6;
    /** Ring hole. */
    private static final int RING_HOLE = 3;

    /** Utility class: it is not instantiated. */
    private JewelPainter() {
    }

    /**
     * Draws a jewel of the given kind centered at the point.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param kind kind of element
     */
    public static void paint(int x, int y, int kind) {
        paint(x, y, kind, BgiColor.values()[kind]);
    }

    /**
     * Draws a jewel of the given kind in a fixed color (used to make it flash).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param kind kind of element
     * @param fill the fill
     */
    public static void paint(int x, int y, int kind, BgiColor fill) {
        setColor(BgiColor.BLACK);
        setFillStyle(FillPattern.SOLID, fill);
        fillEllipse(x, y, RADIUS, RADIUS);
        BgiColor shapeColor = fill == BgiColor.WHITE ? BgiColor.BLACK : BgiColor.WHITE;
        setColor(shapeColor);
        setFillStyle(FillPattern.SOLID, shapeColor);
        drawShape(x, y, kind, fill);
    }

    /**
     * Erases the jewel at the point with the black background.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    public static void erase(int x, int y) {
        setColor(BgiColor.BLACK);
        setFillStyle(FillPattern.SOLID, BgiColor.BLACK);
        fillEllipse(x, y, RADIUS, RADIUS);
    }

    /**
     * Draws the shape of the kind with the current color and fill; {@code background} is for the ring's hole.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param kind kind of element
     * @param background background color
     */
    private static void drawShape(int x, int y, int kind, BgiColor background) {
        int s = SHAPE_SIZE;
        switch (kind) {
            case 1 -> fillPoly(x, y - s - 1, x + s, y, x, y + s + 1, x - s, y);
            case 2 -> bar(x - s + 1, y - s + 1, x + s - 1, y + s - 1);
            case 3 -> fillPoly(x, y - s, x + s, y + s - 1, x - s, y + s - 1);
            case 4 -> {
                bar(x - 2, y - s, x + 2, y + s);
                bar(x - s, y - 2, x + s, y + 2);
            }
            case 5 -> {
                fillEllipse(x, y, s, s);
                setColor(background);
                setFillStyle(FillPattern.SOLID, background);
                fillEllipse(x, y, RING_HOLE, RING_HOLE);
            }
            case 6 -> fillPoly(x - s, y - s + 1, x + s, y - s + 1, x, y + s);
            default -> throw new IllegalArgumentException("Unknown jewel kind: " + kind);
        }
    }
}
