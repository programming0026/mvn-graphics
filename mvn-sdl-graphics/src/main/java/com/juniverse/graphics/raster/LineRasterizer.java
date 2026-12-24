package com.juniverse.graphics.raster;

/**
 * Rasterization of line segments using Bresenham's algorithm.
 */
public final class LineRasterizer {

    /** Utility class: it is not instantiated. */
    private LineRasterizer() {
    }

    /**
     * Generates, in order, all the pixels of the segment (both endpoints included).
     *
     * @param x0 x coordinate of the first end
     * @param y0 y coordinate of the first end
     * @param x1 x coordinate of the first point
     * @param y1 y coordinate of the first point
     * @param sink receiver of the generated pixels
     */
    public static void trace(int x0, int y0, int x1, int y1, PointSink sink) {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int stepX = x0 < x1 ? 1 : -1;
        int stepY = y0 < y1 ? 1 : -1;
        int error = dx + dy;
        int x = x0;
        int y = y0;
        while (true) {
            sink.accept(x, y);
            if (x == x1 && y == y1) {
                return;
            }
            int doubled = 2 * error;
            if (doubled >= dy) {
                error += dy;
                x += stepX;
            }
            if (doubled <= dx) {
                error += dx;
                y += stepY;
            }
        }
    }

    /**
     * Tells whether the segment is mostly horizontal (|dx| &gt;= |dy|).
     *
     * @param x0 x coordinate of the first end
     * @param y0 y coordinate of the first end
     * @param x1 x coordinate of the first point
     * @param y1 y coordinate of the first point
     * @return {@code true} if it is
     */
    public static boolean isMostlyHorizontal(int x0, int y0, int x1, int y1) {
        return Math.abs(x1 - x0) >= Math.abs(y1 - y0);
    }
}
