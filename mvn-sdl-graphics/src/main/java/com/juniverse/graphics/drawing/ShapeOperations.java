package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.PointDto;

import java.util.List;

/**
 * Pixel and outline operations (unfilled shapes).
 */
public interface ShapeOperations {

    /**
     * Draws a pixel with the given color code.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param colorCode BGI color index or encoded RGB color
     */
    void putPixel(int x, int y, int colorCode);

    /**
     * Reads the color code of a pixel (0 if outside the drawable area).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @return the color code, 0 outside the area
     */
    int getPixel(int x, int y);

    /**
     * Draws the outline of a rectangle with the current line style.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    void rectangle(int left, int top, int right, int bottom);

    /**
     * Draws a circle.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param radius radius in pixels
     */
    void circle(int x, int y, int radius);

    /**
     * Draws a circular arc between two angles (in degrees).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radius radius in pixels
     */
    void arc(int x, int y, int startAngle, int endAngle, int radius);

    /**
     * Draws an elliptical arc between two angles (in degrees).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    void ellipse(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY);

    /**
     * Draws an open polyline with the given vertices.
     *
     * @param points points to use
     */
    void drawPoly(List<PointDto> points);
}
