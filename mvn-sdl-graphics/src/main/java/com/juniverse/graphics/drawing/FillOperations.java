package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.PointDto;

import java.util.List;

/**
 * Operations for shapes filled with the current fill pattern and color.
 */
public interface FillOperations {

    /**
     * Fills a rectangle without drawing its border.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     */
    void bar(int left, int top, int right, int bottom);

    /**
     * Draws a filled bar with a three-dimensional outline.
     *
     * @param left left edge, inclusive
     * @param top top edge, inclusive
     * @param right right edge, inclusive
     * @param bottom bottom edge, inclusive
     * @param depth depth of the bar
     * @param drawTop whether to draw the top face
     */
    void bar3d(int left, int top, int right, int bottom, int depth, boolean drawTop);

    /**
     * Draws and fills a complete ellipse.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    void fillEllipse(int x, int y, int radiusX, int radiusY);

    /**
     * Draws and fills a closed polygon.
     *
     * @param points points to use
     */
    void fillPoly(List<PointDto> points);

    /**
     * Draws and fills a circular sector ("pie slice").
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radius radius in pixels
     */
    void pieSlice(int x, int y, int startAngle, int endAngle, int radius);

    /**
     * Draws and fills an elliptical sector.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    void sector(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY);

    /**
     * Fills the region containing (x, y) delimited by the border color.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param borderColorCode color of the border that limits the region
     */
    void floodFill(int x, int y, int borderColorCode);
}
