package com.juniverse.graphics.drawing;

/**
 * Line and current position (CP) operations.
 */
public interface LineOperations {

    /**
     * Draws a line between two points (does not modify the current position).
     *
     * @param x1 x coordinate of the first point
     * @param y1 y coordinate of the first point
     * @param x2 x coordinate of the second point
     * @param y2 y coordinate of the second point
     */
    void line(int x1, int y1, int x2, int y2);

    /**
     * Draws a line from the current position to (x, y) and moves the position.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    void lineTo(int x, int y);

    /**
     * Draws a line relative to the current position and moves the position.
     *
     * @param dx horizontal displacement
     * @param dy vertical displacement
     */
    void lineRel(int dx, int dy);

    /**
     * Moves the current position to (x, y).
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     */
    void moveTo(int x, int y);

    /**
     * Moves the current position relatively.
     *
     * @param dx horizontal displacement
     * @param dy vertical displacement
     */
    void moveRel(int dx, int dy);

    /**
     * x coordinate of the current position (relative to the viewport).
     *
     * @return the x
     */
    int getX();

    /**
     * y coordinate of the current position (relative to the viewport).
     *
     * @return the y
     */
    int getY();
}
