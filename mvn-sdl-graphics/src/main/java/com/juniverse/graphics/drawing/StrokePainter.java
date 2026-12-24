package com.juniverse.graphics.drawing;

import com.juniverse.graphics.dto.PointDto;
import com.juniverse.graphics.raster.EllipseRasterizer;
import com.juniverse.graphics.raster.LineRasterizer;
import com.juniverse.graphics.raster.PixelSet;
import com.juniverse.graphics.dto.LineSettingsDto;

import java.util.List;

/**
 * Draws outlines applying the current line style, thickness, color and
 * write mode.
 * <p>
 * Each outline is first accumulated in a {@link PixelSet} so that no
 * pixel is drawn twice (important in XOR mode).
 */
public final class StrokePainter {

    /** Context. */
    private final DrawingContext context;

    /**
     * Creates a new {@code StrokePainter}.
     *
     * @param context the context
     */
    public StrokePainter(DrawingContext context) {
        this.context = context;
    }

    /**
     * Draws a polyline with the current line style.
     *
     * @param points points to use
     */
    public void strokePolyline(List<PointDto> points) {
        LineSettingsDto settings = context.state().lineSettings();
        int pattern = settings.effectivePattern();
        int thickness = settings.thickness();
        PixelSet pixels = new PixelSet();
        int[] step = {0};
        for (int i = 0; i + 1 < points.size(); i++) {
            PointDto a = points.get(i);
            PointDto b = points.get(i + 1);
            boolean horizontal = LineRasterizer.isMostlyHorizontal(a.x(), a.y(), b.x(), b.y());
            LineRasterizer.trace(a.x(), a.y(), b.x(), b.y(), (x, y) -> {
                if (isPatternBitSet(pattern, step[0]++)) {
                    addThick(pixels, x, y, thickness, horizontal);
                }
            });
        }
        if (points.size() == 1) {
            PointDto only = points.getFirst();
            addThick(pixels, only.x(), only.y(), thickness, true);
        }
        paint(pixels);
    }

    /**
     * Draws a solid elliptical arc with the current thickness.
     *
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    public void strokeArc(int x, int y, int startAngle, int endAngle, int radiusX, int radiusY) {
        PixelSet pixels = new PixelSet();
        addArc(pixels, x, y, startAngle, endAngle, radiusX, radiusY);
        paint(pixels);
    }

    /**
     * Adds to a set the pixels of a solid arc with the current thickness.
     *
     * @param pixels pixels to use
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param startAngle start angle in degrees
     * @param endAngle end angle in degrees
     * @param radiusX horizontal radius
     * @param radiusY vertical radius
     */
    public void addArc(PixelSet pixels, int x, int y, int startAngle, int endAngle, int radiusX, int radiusY) {
        int thickness = context.state().lineSettings().thickness();
        EllipseRasterizer.traceArc(x, y, radiusX, radiusY, startAngle, endAngle,
                (px, py) -> addSquare(pixels, px, py, thickness));
    }

    /**
     * Adds to a set the pixels of a solid segment with the current thickness.
     *
     * @param pixels pixels to use
     * @param x0 x coordinate of the first end
     * @param y0 y coordinate of the first end
     * @param x1 x coordinate of the first point
     * @param y1 y coordinate of the first point
     */
    public void addSolidLine(PixelSet pixels, int x0, int y0, int x1, int y1) {
        int thickness = context.state().lineSettings().thickness();
        boolean horizontal = LineRasterizer.isMostlyHorizontal(x0, y0, x1, y1);
        LineRasterizer.trace(x0, y0, x1, y1, (x, y) -> addThick(pixels, x, y, thickness, horizontal));
    }

    /**
     * Draws all the pixels of the set with the current color and mode.
     *
     * @param pixels pixels to use
     */
    public void paint(PixelSet pixels) {
        DrawingState state = context.state();
        int argb = state.colorArgb();
        pixels.forEach((x, y) -> context.canvas().plot(x, y, argb, state.writeMode()));
    }

    /**
     * Tells whether a step of the line pattern is painted.
     *
     * @param pattern fill pattern
     * @param step the step
     * @return {@code true} if it is
     */
    private static boolean isPatternBitSet(int pattern, int step) {
        return (pattern & (0x8000 >>> (step & 15))) != 0;
    }

    /**
     * Adds a pixel widened to the line thickness.
     *
     * @param pixels pixels to use
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param thickness line thickness in pixels
     * @param horizontal horizontal justification
     */
    private static void addThick(PixelSet pixels, int x, int y, int thickness, boolean horizontal) {
        int half = thickness / 2;
        for (int offset = -half; offset <= half; offset++) {
            if (horizontal) {
                pixels.accept(x, y + offset);
            } else {
                pixels.accept(x + offset, y);
            }
        }
    }

    /**
     * Adds a square of pixels of the line thickness.
     *
     * @param pixels pixels to use
     * @param x x coordinate, in pixels
     * @param y y coordinate, in pixels
     * @param thickness line thickness in pixels
     */
    private static void addSquare(PixelSet pixels, int x, int y, int thickness) {
        int half = thickness / 2;
        for (int dy = -half; dy <= half; dy++) {
            for (int dx = -half; dx <= half; dx++) {
                pixels.accept(x + dx, y + dy);
            }
        }
    }
}
